import io.atlassian.fugue.Pair;
import org.junit.Test;

import uk.ac.bris.cs.scotlandyard.model.Board.GameState;
import uk.ac.bris.cs.scotlandyard.model.Move;
import uk.ac.bris.cs.scotlandyard.model.Player;
import uk.ac.bris.cs.scotlandyard.model.ScotlandYard;
import uk.ac.bris.cs.scotlandyard.ui.ai.BFS;
import uk.ac.bris.cs.scotlandyard.ui.ai.MiniMax;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import static org.assertj.core.api.Assertions.assertThat;
import static uk.ac.bris.cs.scotlandyard.model.Piece.Detective.BLUE;
import static uk.ac.bris.cs.scotlandyard.model.Piece.Detective.RED;
import static uk.ac.bris.cs.scotlandyard.model.Piece.MrX.MRX;
public class MinimaxTest extends ParameterisedModelTestBase{
    MiniMax ai = new MiniMax();
    long time = 120;
    @Test
    public void testIfCorrectNodeIsChosen(){
        /*There is a total of 5 moves that mrX can do and 4 moves the detective can do
        * So there is a total of 20 possible gameStates in the game tree considered*/

        var mrX = new Player(MRX, makeTickets(1,0,0,0,0), 124);
        var blue = new Player(BLUE, makeTickets(1,0,0,0,0), 79);
        GameState state = gameStateFactory.build(standard24MoveSetup(), mrX, blue);
        Move pickedMove = ai.pickMove(state, new Pair<Long, TimeUnit>(time, TimeUnit.SECONDS));

        Move bestMove = new Move.SingleMove(mrX.piece(), 124, ScotlandYard.Ticket.TAXI, 130);

        assertThat(pickedMove).isEqualTo(bestMove);

    }
    @Test
    public void testWithMultipleDet(){
        var mrX = new Player(MRX, makeTickets(1,0,0,0,0), 84);
        var blue = new Player(BLUE, makeTickets(1,0,0,0,0), 50);
        var red = new Player(RED, makeTickets(1,0,0,0,0), 104);
        GameState state = gameStateFactory.build(standard24MoveSetup(), mrX, blue, red);
        Move bestMove = new Move.SingleMove(mrX.piece(), 84, ScotlandYard.Ticket.TAXI, 85);
        Move pickedMove = ai.pickMove(state, new Pair<Long, TimeUnit>(time, TimeUnit.SECONDS));

        assertThat(pickedMove).isEqualTo(bestMove);
    }
    @Test
    public void testWithDepth3(){
        //Total of 21 states to consider to find the best move with depth3

        var mrX = new Player(MRX, makeTickets(2,0,0,0,0), 104);
        var blue = new Player(BLUE, makeTickets(1,0,0,0,0), 85);
        GameState state = gameStateFactory.build(standard24MoveSetup(), mrX, blue);
        Move bestMove = new Move.SingleMove(mrX.piece(), 104, ScotlandYard.Ticket.TAXI, 116);
        Move pickedMove = ai.pickMove(state,new Pair<Long, TimeUnit>(time, TimeUnit.SECONDS));
        assertThat(pickedMove).isEqualTo(bestMove);
    }
}
