import org.junit.Test;

import uk.ac.bris.cs.scotlandyard.model.Board;
import uk.ac.bris.cs.scotlandyard.model.Board.GameState;
import uk.ac.bris.cs.scotlandyard.model.Move;
import uk.ac.bris.cs.scotlandyard.model.Player;
import uk.ac.bris.cs.scotlandyard.model.ScotlandYard;
import uk.ac.bris.cs.scotlandyard.ui.ai.BFS;
import uk.ac.bris.cs.scotlandyard.ui.ai.MiniMax;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static uk.ac.bris.cs.scotlandyard.model.Piece.Detective.BLUE;
import static uk.ac.bris.cs.scotlandyard.model.Piece.Detective.GREEN;
import static uk.ac.bris.cs.scotlandyard.model.Piece.Detective.RED;
import static uk.ac.bris.cs.scotlandyard.model.Piece.Detective.WHITE;
import static uk.ac.bris.cs.scotlandyard.model.Piece.MrX.MRX;
import static uk.ac.bris.cs.scotlandyard.model.ScotlandYard.defaultDetectiveTickets;
import static uk.ac.bris.cs.scotlandyard.model.ScotlandYard.defaultMrXTickets;

public class MiniMaxReturnAllTestsTest extends ParameterisedModelTestBase{
    MiniMax ai = new MiniMax();
    @Test
    public void testMiniMaxReturnAllForSingleMove() {
        var mrX = new Player(MRX, makeTickets(1,0,0,0,0), 104);
        var blue = new Player(BLUE, makeTickets(1,0,0,0,0), 160);
        GameState state1 = gameStateFactory.build(standard24MoveSetup(), mrX, blue);
        GameState state2 = gameStateFactory.build(standard24MoveSetup(), mrX, blue);
        List<GameState> gameStateList1 = new ArrayList<>();

        //The two states create states with identical state IDs, so it should get filtered.
        state1 = state1.advance(new Move.SingleMove(mrX.piece(), mrX.location(), ScotlandYard.Ticket.TAXI, 86));
        ai.returnAllStates(state1, state1.getPlayers().size() - 1, gameStateList1);
        state2 = state2.advance(new Move.SingleMove(mrX.piece(), mrX.location(), ScotlandYard.Ticket.TAXI, 116));
        ai.returnAllStates(state2, state2.getPlayers().size() - 1, gameStateList1);
        List<String> allStateIDs = new ArrayList<>();
       for (GameState gs : gameStateList1) {
            allStateIDs.add(ai.createStateID(gs));
       }
        assertThat(allStateIDs).containsExactlyInAnyOrder("10000Optional[161]", "10000Optional[173]",
                "10000Optional[128]", "10000Optional[143]",
                "10000Optional[161]", "10000Optional[173]",
                "10000Optional[128]", "10000Optional[143]");
    }

    @Test
    public void testMiniMaxFilter() {
        var mrX = new Player(MRX, makeTickets(1,0,0,0,0), 104);
        var blue = new Player(BLUE, makeTickets(1,0,0,0,0), 160);

        GameState state = gameStateFactory.build(standard24MoveSetup(), mrX, blue);
        List<GameState> gameStateList1 = new ArrayList<>();
        state = state.advance(new Move.SingleMove(mrX.piece(), mrX.location(), ScotlandYard.Ticket.TAXI, 86));
        GameState duplicate = state;
        ai.returnAllStates(state, state.getPlayers().size() - 1, gameStateList1);
        ai.returnAllStates(duplicate, duplicate.getPlayers().size() - 1, gameStateList1);
        //Filter should remove duplicate game states
        gameStateList1 = ai.filter(gameStateList1);
        List<String> allStateIDs = new ArrayList<>();
        for (GameState gs : gameStateList1) {
            allStateIDs.add(ai.createStateID(gs));
        }
        assertThat(allStateIDs).containsExactlyInAnyOrder("10000Optional[161]", "10000Optional[173]",
                "10000Optional[128]", "10000Optional[143]");
    }
}
