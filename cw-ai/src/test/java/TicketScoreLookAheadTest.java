import org.junit.Test;

import uk.ac.bris.cs.scotlandyard.model.Board.GameState;
import uk.ac.bris.cs.scotlandyard.model.Move;
import uk.ac.bris.cs.scotlandyard.model.Player;
import uk.ac.bris.cs.scotlandyard.model.ScotlandYard;
import uk.ac.bris.cs.scotlandyard.ui.ai.LookAhead;

import static org.assertj.core.api.Assertions.assertThat;
import static uk.ac.bris.cs.scotlandyard.model.Piece.Detective.BLUE;
import static uk.ac.bris.cs.scotlandyard.model.Piece.Detective.GREEN;
import static uk.ac.bris.cs.scotlandyard.model.Piece.Detective.RED;
import static uk.ac.bris.cs.scotlandyard.model.Piece.Detective.WHITE;
import static uk.ac.bris.cs.scotlandyard.model.Piece.MrX.MRX;
import static uk.ac.bris.cs.scotlandyard.model.ScotlandYard.defaultDetectiveTickets;
import static uk.ac.bris.cs.scotlandyard.model.ScotlandYard.defaultMrXTickets;

public class TicketScoreLookAheadTest extends ParameterisedModelTestBase{
    LookAhead ai = new LookAhead();
    @Test
    public void testTickScoreCorrectlyForSingleMove(){
        var mrX = new Player(MRX, defaultMrXTickets(), 67);
        var mrX1 = new Player(MRX, defaultMrXTickets(), 115);
        var blue = new Player(BLUE, defaultDetectiveTickets(), 133);
        var red = new Player(RED, defaultDetectiveTickets(), 108);
        var green = new Player(GREEN, defaultDetectiveTickets(), 129);
        var white = new Player(WHITE, defaultDetectiveTickets(), 79);
        GameState state1 = gameStateFactory.build(standard24MoveSetup(), mrX, blue, red, green, white);
        GameState state2 = gameStateFactory.build(standard24MoveSetup(), mrX1, blue, red, green, white);
        Move move1 = new Move.SingleMove(mrX.piece(), mrX.location(), ScotlandYard.Ticket.TAXI, 68);
        Move move2 = new Move.SingleMove(mrX.piece(), mrX.location(), ScotlandYard.Ticket.BUS, 89);
        Move move3 = new Move.SingleMove(mrX.piece(), mrX.location(), ScotlandYard.Ticket.UNDERGROUND, 102);
        Move move4 = new Move.SingleMove(mrX.piece(), mrX.location(), ScotlandYard.Ticket.SECRET, 108);

        assertThat(ai.CalculateTicketScore(state1, move1)).isEqualTo(1);
        assertThat(ai.CalculateTicketScore(state1, move2)).isEqualTo(1);
        assertThat(ai.CalculateTicketScore(state1, move3)).isEqualTo(1);
        assertThat(ai.CalculateTicketScore(state2, move4)).isEqualTo(4);
    }

    @Test
    public void testTickScoreCorrectlyForDoubleMove(){
        var mrX = new Player(MRX, defaultMrXTickets(), 67);
        var blue = new Player(BLUE, defaultDetectiveTickets(), 133);
        var red = new Player(RED, defaultDetectiveTickets(), 108);
        var green = new Player(GREEN, defaultDetectiveTickets(), 129);
        var white = new Player(WHITE, defaultDetectiveTickets(), 79);
        GameState state1 = gameStateFactory.build(standard24MoveSetup(), mrX, blue, red, green, white);
        Move move1 = new Move.DoubleMove(mrX.piece(), mrX.location(), ScotlandYard.Ticket.BUS, 102, ScotlandYard.Ticket.TAXI, 103);

        assertThat(ai.CalculateTicketScore(state1, move1)).isEqualTo(12);
    }
}
