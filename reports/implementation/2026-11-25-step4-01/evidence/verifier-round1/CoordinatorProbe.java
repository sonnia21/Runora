import com.runora.app.coordination.*;
import com.runora.app.data.repository.PlannerRepository;
import com.runora.app.model.*;
import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.concurrent.CancellationException;
import java.util.Locale;
import kotlin.Unit;
import kotlin.coroutines.*;
import kotlinx.coroutines.*;

public class CoordinatorProbe {
    enum Mode { SUCCESS, REFRESH_FAILURE, REFRESH_TIMEOUT, SCHEDULE_TIMEOUT, CANCEL_WRITE }
    static class Case {
        int commits, requests, retries, successes, cancelled;
        Mode mode;
        Case(Mode mode) { this.mode = mode; }
        PlannerRepository repo() {
            return (PlannerRepository) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class[]{PlannerRepository.class}, (p,m,args) -> {
                    if (mode == Mode.CANCEL_WRITE) throw new CancellationException("write cancelled");
                    return new RepoResult.Success<String>("committed-" + ++commits);
                });
        }
        @SuppressWarnings({"unchecked","rawtypes"})
        Object timed(Continuation<?> next) {
            return TimeoutKt.withTimeout(10L, (scope, cont) -> DelayKt.delay(5000L, cont), (Continuation) next);
        }
        TaskWidgetRefresh widgets() {
            return new TaskWidgetRefresh() {
                public Object refreshAll(Continuation<? super WidgetRefreshResult> next) {
                    requests++;
                    if (mode == Mode.REFRESH_FAILURE) throw new IllegalStateException("widget unavailable");
                    if (mode == Mode.REFRESH_TIMEOUT) return timed(next);
                    return mode == Mode.SCHEDULE_TIMEOUT ? WidgetRefreshResult.RETRY_REQUIRED : WidgetRefreshResult.UPDATED;
                }
                public Object scheduleRetry(Continuation<? super Unit> next) {
                    retries++;
                    return mode == Mode.SCHEDULE_TIMEOUT ? timed(next) : Unit.INSTANCE;
                }
            };
        }
        void run() throws Exception {
            TaskMutationCoordinator coord = new TaskMutationCoordinator(repo(), widgets());
            TaskInput input = new TaskInput("fixture", LocalDate.of(2026,11,19), null);
            CompletableJob caller = JobKt.Job((Job) null);
            for (int i = 0; i < 2; i++) {
                try {
                    RepoResult<String> result = BuildersKt.runBlocking(caller, (s,next) -> coord.createTask(input,next));
                    if (result instanceof RepoResult.Success) { successes++; break; }
                } catch (CancellationException cancel) {
                    cancelled++;
                    System.out.println(mode + " exception=" + cancel.getClass().getSimpleName() + " callerActive=" + caller.isActive());
                    if (mode == Mode.CANCEL_WRITE) break;
                }
            }
            System.out.printf(Locale.ROOT,"%s commits=%d refreshes=%d retries=%d successfulResults=%d cancellations=%d%n",
                mode, commits, requests, retries, successes, cancelled);
            if (mode == Mode.CANCEL_WRITE) {
                if (commits != 0 || requests != 0 || cancelled != 1) throw new AssertionError("Cancelled DB write");
            } else if (commits != 1 || successes != 1 || requests != 1 ||
                    retries != (mode == Mode.SUCCESS ? 0 : 1)) {
                throw new AssertionError("Committed write lost its Success or expected refresh/retry");
            }
        }
    }
    public static void main(String[] args) throws Exception {
        int failed=0;
        for(Mode mode : Mode.values()) {
            try {new Case(mode).run();}
            catch(AssertionError error) { System.out.println("FAIL " + mode + " " + error.getMessage()); failed++; }
        }
        System.out.println("Failed contract scenarios=" + failed);
        if(failed!=0) System.exit(1);
    }
}
