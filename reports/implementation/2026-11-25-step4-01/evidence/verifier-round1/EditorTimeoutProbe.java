import com.runora.app.coordination.*;
import com.runora.app.data.repository.PlannerRepository;
import com.runora.app.ui.editor.*;
import androidx.lifecycle.SavedStateHandle;
import kotlinx.coroutines.Dispatchers;
import kotlinx.coroutines.flow.FlowKt;
import kotlinx.coroutines.test.*;
import java.time.LocalDate;

public class EditorTimeoutProbe {
    public static void main(String[] args) {
        TestCoroutineScheduler clock = new TestCoroutineScheduler();
        TestDispatchers.setMain(Dispatchers.INSTANCE, TestCoroutineDispatchersKt.StandardTestDispatcher(clock, null));
        int violations = 0;
        try {
            for (CoordinatorProbe.Mode mode : new CoordinatorProbe.Mode[] {
                    CoordinatorProbe.Mode.SUCCESS, CoordinatorProbe.Mode.REFRESH_FAILURE,
                    CoordinatorProbe.Mode.REFRESH_TIMEOUT, CoordinatorProbe.Mode.SCHEDULE_TIMEOUT}) {
                CoordinatorProbe.Case fixture = new CoordinatorProbe.Case(mode);
                PlannerRepository repo = fixture.repo();
                PlanEditorViewModel editor = new PlanEditorViewModel(new SavedStateHandle(), EditorKind.TASK,
                    new EditorTarget.New(LocalDate.of(2026,11,19)), repo,
                    new TaskMutationCoordinator(repo,fixture.widgets()), id -> FlowKt.emptyFlow());
                editor.changeTitle("Fixture");
                for (int tap=1; tap<=2; tap++) {
                    editor.save();
                    clock.advanceUntilIdle();
                    EditorUiState after = editor.getState().getValue();
                    System.out.printf("%s tap=%d commits=%d finished=%b isSaving=%b writeError=%b retries=%d%n",
                        mode,tap,fixture.commits,after.getFinished(),after.isSaving(),after.getWriteError(),fixture.retries);
                    if (editor.consumeFinish()) break;
                }
                if (fixture.commits != 1 || !editor.getState().getValue().getFinished()) violations++;
            }
        } finally { TestDispatchers.resetMain(Dispatchers.INSTANCE); }
        System.out.println("Failed editor cases="+violations);
        if (violations>0) System.exit(1);
    }
}
