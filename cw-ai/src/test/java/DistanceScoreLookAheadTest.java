import org.junit.Test;

import uk.ac.bris.cs.scotlandyard.model.Board.GameState;
import uk.ac.bris.cs.scotlandyard.model.Move;
import uk.ac.bris.cs.scotlandyard.model.Player;
import uk.ac.bris.cs.scotlandyard.model.ScotlandYard;
import uk.ac.bris.cs.scotlandyard.ui.ai.LookAhead;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static uk.ac.bris.cs.scotlandyard.model.Piece.Detective.BLUE;
import static uk.ac.bris.cs.scotlandyard.model.Piece.Detective.GREEN;
import static uk.ac.bris.cs.scotlandyard.model.Piece.Detective.RED;
import static uk.ac.bris.cs.scotlandyard.model.Piece.Detective.WHITE;
import static uk.ac.bris.cs.scotlandyard.model.Piece.MrX.MRX;
import static uk.ac.bris.cs.scotlandyard.model.ScotlandYard.defaultDetectiveTickets;
import static uk.ac.bris.cs.scotlandyard.model.ScotlandYard.defaultMrXTickets;


public class DistanceScoreLookAheadTest extends ParameterisedModelTestBase {
    LookAhead ai = new LookAhead();
    @Test
    public void testSingleMovesEvaluatedCorrectly(){
        var mrX = new Player(MRX, defaultMrXTickets(), 81);
        var blue = new Player(BLUE, defaultDetectiveTickets(), 34);
        var red = new Player(RED, defaultDetectiveTickets(), 89);
        GameState state = gameStateFactory.build(standard24MoveSetup(), mrX, blue, red);
        Move move = new Move.SingleMove(mrX.piece(), mrX.location(), ScotlandYard.Ticket.TAXI, 64);

        //Blue: 2 moves away
        //Red : 3 moves away
        assertThat(ai.calculateDistanceScore(state, move)).isEqualTo(5);
    }

    @Test
    public void testDoubleMovesEvaluatedCorrectly(){
        /*This test sees if the score is calculated based on the 2nd(final)
         destination instead of the first destination*/
        var mrX = new Player(MRX, defaultMrXTickets(), 13);
        var blue = new Player(BLUE, defaultDetectiveTickets(), 39);
        var red = new Player(RED, defaultDetectiveTickets(), 22);
        GameState state = gameStateFactory.build(standard24MoveSetup(), mrX, blue, red);
        Move move = new Move.DoubleMove(mrX.piece(), mrX.location(), ScotlandYard.Ticket.BUS, 82,
                ScotlandYard.Ticket.BUS, 67);

        assertThat(ai.calculateDistanceScore(state, move)).isNotEqualTo(5);
        assertThat(ai.calculateDistanceScore(state, move)).isEqualTo(4);

    }
    @Test
    public void testLosingMovesEvaluatedCorrectly(){
        var mrX = new Player(MRX, defaultMrXTickets(), 139);
        var blue = new Player(BLUE, defaultDetectiveTickets(), 155);
        var red = new Player(RED, defaultDetectiveTickets(), 163);
        var green = new Player(GREEN, defaultDetectiveTickets(), 82);
        GameState state = gameStateFactory.build(standard24MoveSetup(), mrX, blue, red, green);
        /*This move travels to a destination, 1 distance away from blue detective,
        thus should be evaluated with a score less than 0*/
        Move move = new Move.SingleMove(mrX.piece(), mrX.location(), ScotlandYard.Ticket.TAXI, 154);
        Move move2 = new Move.SingleMove(mrX.piece(), mrX.location(), ScotlandYard.Ticket.TAXI, 153);
        Move move3 = new Move.DoubleMove(mrX.piece(), mrX.location(), ScotlandYard.Ticket.TAXI, 154, ScotlandYard.Ticket.TAXI, 140);

        assertThat(ai.calculateDistanceScore(state, move)).isLessThan(0);
        assertThat(ai.calculateDistanceScore(state, move2)).isLessThan(0);
        assertThat(ai.calculateDistanceScore(state, move3)).isLessThan(0);

    }

    @Test
    public void testAllMovesEvaluatedCorrectly(){
        var mrX = new Player(MRX, makeTickets(4, 3, 3, 0, 0), 104);
        var blue = new Player(BLUE, defaultDetectiveTickets(), 133);
        var red = new Player(RED, defaultDetectiveTickets(), 108);
        var green = new Player(GREEN, defaultDetectiveTickets(), 129);
        var white = new Player(WHITE, defaultDetectiveTickets(), 79);
        GameState state = gameStateFactory.build(standard24MoveSetup(), mrX, blue, red, green, white);
        List<Integer> integerList = new ArrayList<>();
        for(Move move : state.getAvailableMoves()){
            integerList.add(ai.calculateDistanceScore(state, move));
        }
        assertThat(integerList).containsExactlyInAnyOrder(11, -92);
    }




}
