import io.atlassian.fugue.Pair;
import org.junit.Test;
import uk.ac.bris.cs.scotlandyard.model.Board.GameState;
import uk.ac.bris.cs.scotlandyard.model.Move;
import uk.ac.bris.cs.scotlandyard.model.Player;
import uk.ac.bris.cs.scotlandyard.model.ScotlandYard;
import uk.ac.bris.cs.scotlandyard.ui.ai.LookAhead;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static uk.ac.bris.cs.scotlandyard.model.Piece.Detective.BLUE;
import static uk.ac.bris.cs.scotlandyard.model.Piece.Detective.GREEN;
import static uk.ac.bris.cs.scotlandyard.model.Piece.Detective.RED;
import static uk.ac.bris.cs.scotlandyard.model.Piece.MrX.MRX;
import static uk.ac.bris.cs.scotlandyard.model.ScotlandYard.defaultDetectiveTickets;

public class PickMoveLookAheadTest  extends ParameterisedModelTestBase  {

    LookAhead ai = new LookAhead();
    long time = 120;
    @Test
    public void testLosingMoveNotPicked(){
        var mrX = new Player(MRX, makeTickets(1,0,0,0,1), 115);
        var blue = new Player(BLUE, defaultDetectiveTickets(), 133);
        var red = new Player(RED, defaultDetectiveTickets(), 102);
        GameState state = gameStateFactory.build(standard24MoveSetup(), mrX, blue, red);
        Move pickedMove = ai.pickMove(state, new Pair<Long, TimeUnit>(time, TimeUnit.SECONDS));
        Move bestMove = new Move.SingleMove(mrX.piece(), mrX.location(), ScotlandYard.Ticket.SECRET, 108);
        assertThat(pickedMove).isEqualTo(bestMove);
    }
    @Test
    public void bestMovePicked(){
        var mrX = new Player(MRX, makeTickets(1,1,1,1,0), 52);
        var blue = new Player(BLUE, defaultDetectiveTickets(), 67);
        var red = new Player(RED, defaultDetectiveTickets(), 108);
        var green = new Player(GREEN, defaultDetectiveTickets(), 34);
        GameState state = gameStateFactory.build(standard24MoveSetup(), mrX, blue, red);
        Move pickedMove = ai.pickMove(state, new Pair<Long, TimeUnit>(time, TimeUnit.SECONDS));

        //There's two equally good moves in this scenario
        List<Move> bestMoves = new ArrayList<>(Arrays.asList(
                new Move.SingleMove(mrX.piece(), 52, ScotlandYard.Ticket.TAXI, 40),
                new Move.SingleMove(mrX.piece(), 52, ScotlandYard.Ticket.TAXI, 39)
        ));

        assertThat(pickedMove).isIn(bestMoves);
    }
}
