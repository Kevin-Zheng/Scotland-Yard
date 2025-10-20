
import org.junit.runner.RunWith;
import org.junit.runners.Suite;

/** NOTE: The skeleton code and the helper classes (ModelFactories and ParameterisedModelTestBase) for testing has been
taken from the coursework directly. Only the specific tests have been written by us.
 */
@RunWith(Suite.class)
@Suite.SuiteClasses({
       BFSTest.class,
       DistanceScoreLookAheadTest.class,
       DistanceScoreMinimaxTest.class,
       TicketScoreLookAheadTest.class,
       PickMoveLookAheadTest.class,
       MiniMaxReturnAllTestsTest.class,
       MinimaxTest.class
})
public class AllTests {}
