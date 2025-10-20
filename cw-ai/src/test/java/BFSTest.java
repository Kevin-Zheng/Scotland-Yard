import org.junit.Test;

import uk.ac.bris.cs.scotlandyard.model.Board.GameState;
import uk.ac.bris.cs.scotlandyard.model.Player;
import uk.ac.bris.cs.scotlandyard.ui.ai.BFS;

import static org.assertj.core.api.Assertions.assertThat;
import static uk.ac.bris.cs.scotlandyard.model.Piece.Detective.BLUE;
import static uk.ac.bris.cs.scotlandyard.model.Piece.Detective.GREEN;
import static uk.ac.bris.cs.scotlandyard.model.Piece.Detective.RED;
import static uk.ac.bris.cs.scotlandyard.model.Piece.Detective.WHITE;
import static uk.ac.bris.cs.scotlandyard.model.Piece.MrX.MRX;
import static uk.ac.bris.cs.scotlandyard.model.ScotlandYard.defaultDetectiveTickets;

public class BFSTest extends ParameterisedModelTestBase{

    @Test
    public void testBFSConsidersAllTransport(){
        var mrX = new Player(MRX, makeTickets(4, 3, 3, 2, 5), 163);
        var blue = new Player(BLUE, defaultDetectiveTickets(), 146);
        var red = new Player(RED, defaultDetectiveTickets(), 111);
        var green = new Player(GREEN, defaultDetectiveTickets(), 144);
        GameState state = gameStateFactory.build(standard24MoveSetup(), mrX, blue, red, green);
        //Test that the taxi route from 146 to 163 is considered
        assertThat(BFS.FindDistance(state,1)[13]).isEqualTo(2);
    }

    @Test
    public void testFerryRoutesNotConsidered(){
        /*Ferry routes shouldn't be considered when calculating the distance
        * between MrX and detectives since only MrX can use these ferry routes*/
        var mrX = new Player(MRX, makeTickets(4, 3, 3, 2, 5), 108);
        var blue = new Player(BLUE, defaultDetectiveTickets(), 115);
        GameState state = gameStateFactory.build(standard24MoveSetup(), mrX, blue);

        assertThat(BFS.FindDistance(state, mrX.location())[blue.location()]).isNotEqualTo(1);
        assertThat(BFS.FindDistance(state, mrX.location())[blue.location()]).isEqualTo(3);
    }
    @Test
    public void testBFSFindsShortestDistance(){
        var mrX = new Player(MRX, makeTickets(4, 3, 3, 2, 5), 104);
        var blue = new Player(BLUE, defaultDetectiveTickets(), 133);
        var red = new Player(RED, defaultDetectiveTickets(), 108);
        var green = new Player(GREEN, defaultDetectiveTickets(), 116);
        var white = new Player(WHITE, defaultDetectiveTickets(), 79);
        GameState state = gameStateFactory.build(standard24MoveSetup(), mrX, blue, red, green, white);
        assertThat(BFS.FindDistance(state, mrX.location())[blue.location()]).isEqualTo(3);
        assertThat(BFS.FindDistance(state, mrX.location())[red.location()]).isEqualTo(2);
        assertThat(BFS.FindDistance(state, mrX.location())[green.location()]).isEqualTo(1);
        assertThat(BFS.FindDistance(state, mrX.location())[white.location()]).isEqualTo(4);
    }

    @Test
    public void testBFSFindsShortestDistanceForLongRoutes(){
        var mrX = new Player(MRX, makeTickets(4, 3, 3, 2, 5), 89);
        var blue = new Player(BLUE, defaultDetectiveTickets(), 177);
        var red = new Player(RED, defaultDetectiveTickets(), 31);
        GameState state = gameStateFactory.build(standard24MoveSetup(), mrX, blue, red);
        assertThat(BFS.FindDistance(state, mrX.location())[blue.location()]).isEqualTo(4);
        assertThat(BFS.FindDistance(state, mrX.location())[red.location()]).isEqualTo(5);
    }


}
