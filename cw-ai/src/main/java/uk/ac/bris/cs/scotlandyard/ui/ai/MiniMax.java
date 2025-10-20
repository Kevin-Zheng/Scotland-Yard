package uk.ac.bris.cs.scotlandyard.ui.ai;
import io.atlassian.fugue.Pair;
import uk.ac.bris.cs.scotlandyard.model.*;

import javax.annotation.Nonnull;
import java.awt.font.GlyphMetrics;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class MiniMax implements Ai {
    private double miniMax(Board.GameState state, int depth, boolean isMrXTurn, double alpha, double beta, int mrXlocation){
        //If the winner list is not empty, it means the game has ended.
        if(depth == 0 || !state.getWinner().isEmpty()){
            //This is the base case, return the score of the game state
            return distanceScore(state, mrXlocation) + 0.05*ticketScore(state);
        }
        if(isMrXTurn){
            double maxEval = Double.NEGATIVE_INFINITY;
            for(Move move : state.getAvailableMoves()){

                //Visitor pattern used to pick the final destination of mrX
                mrXlocation = move.accept(new Move.Visitor<Integer>() {
                    @Override
                    public Integer visit(Move.SingleMove move) {return move.destination;}
                    @Override
                    public Integer visit(Move.DoubleMove move) {return move.destination2;}
                });
                //Recursively call minimax on each child state
                double eval = miniMax(state.advance(move), depth - 1, false, alpha, beta, mrXlocation);
                //If a better score is found, update maxEval for maximiser
                if(eval > maxEval){
                    maxEval = eval;
                }
                //Alpha is the best outcome found so far
                if(eval >= alpha){
                    alpha = eval;
                }
                //This game state won't be picked in this case, so no need to go through it, so we break
                if(beta <= alpha){
                    break;
                }
            }
            return maxEval;
        }
        else{
            double minEval = Double.POSITIVE_INFINITY;
            List<Board.GameState> allStates = new ArrayList<>();
            //These two lines find and filter all possible game states after the detectives make their moves:
            returnAllStates(state, state.getPlayers().size() - 1, allStates);
            allStates = filter(allStates);
            for(Board.GameState state1 : allStates){
                double eval = miniMax(state1, depth - 1, true, alpha, beta, mrXlocation);
                if(eval < minEval){
                    minEval = eval;
                }
                //Beta is the best outcome found so far for the detectives
                if(eval <= beta){
                    beta = eval;
                }
                if(beta <= alpha){
                    break;
                }
            }
            return  minEval;
        }

    }
    @Nonnull
    @Override
    public String name() {return "miniMaxAI";}

    /*This is a helper function to create list of all possible
    game states a game can end up in during the detectives turn*/
    public void returnAllStates(Board.GameState state, int depth, List<Board.GameState> out){
        //This is the base case, we add the state to the list of all possible game states
        if(depth == 0 || state.getAvailableMoves().isEmpty()){
            out.add(state);
            return;
        }
        for(Move move : state.getAvailableMoves()){
            //Call the function recursively on all child nodes of a game state
            returnAllStates(state.advance(move), depth - 1, out);
        }

    }

    //This function adds up the shortest distances to all detectives from mrX
    public int distanceScore(Board board, int mrxLocation){
        int totalScore = 0;
        int individualScore = 0;
        //Finds all the shortest distances to all nodes on the map, and stores them in an array
        int dist[] = BFS.FindDistance(board, mrxLocation);
        //Iterate through all detectives to add their individual scores to the total score
        for(Piece piece : board.getPlayers()){
            if(piece.isDetective()){
                Optional<Integer> detLocation = board.getDetectiveLocation((Piece.Detective) piece);
                if(detLocation.isPresent()){
                    individualScore = dist[detLocation.get()];
                    /*If the detective is one move away from mrX this is a losing state since the detective can
                    * catch mrX during their turn, so assign this game state an incredibly low score*/
                    if(individualScore == 1){
                        individualScore = -100;
                    }
                }
                totalScore += individualScore;
            }
        }
        return totalScore;
    }

    /*This function calculated the total value of MrX's tickets, with secret and double tickets having a higher
    * value than the rest*/
    private int ticketScore(Board board){

        //Value attached to each ticket type
        int taxiPoint = 1;
        int busPoint = 1;
        int metroPoint = 1;
        int secretPoint = 4;
        int doublePoint = 10;

        int score = 0;
        for(Piece piece : board.getPlayers()){
            if(piece.isMrX()){
                Optional<Board.TicketBoard> ticketBoard = board.getPlayerTickets(piece);
                //Iterate through all ticket types
                for(ScotlandYard.Ticket ticket : ScotlandYard.Ticket.values()){
                    if(ticketBoard.isPresent()){
                        switch (ticket){
                            case TAXI -> score += taxiPoint * ticketBoard.get().getCount(ticket);
                            case BUS -> score += busPoint* ticketBoard.get().getCount(ticket);
                            case UNDERGROUND -> score += metroPoint* ticketBoard.get().getCount(ticket);
                            case SECRET -> score += secretPoint* ticketBoard.get().getCount(ticket);
                            case DOUBLE -> score += doublePoint* ticketBoard.get().getCount(ticket);
                        }
                    }

                }
            }
        }
        return score;
    }


    public String createStateID(Board.GameState state) {
        StringBuilder stateID = new StringBuilder();

        for (Piece player : state.getPlayers()) {
            //Adds the locations of detectives to the ID
            if(player.isDetective()){
                stateID.append(state.getDetectiveLocation((Piece.Detective) player));
            }

            //Adds the ticket numbers of MrX after detectives move
            if(player.isMrX()){
                for(ScotlandYard.Ticket ticket : ScotlandYard.Ticket.values()){
                    if(state.getPlayerTickets(player).isPresent()){
                        stateID.append(state.getPlayerTickets(player).get().getCount(ticket));
                    }
                }
            }
        }
        return stateID.toString();
    }

    public List<Board.GameState> filter(List<Board.GameState> allStates) {
        Set<String> existingStates = new HashSet<>();
        List<Board.GameState> uniqueStates = new ArrayList<>();

        //Only add a state to our final list if it is not already in
        for (Board.GameState currentState : allStates) {
            String id = createStateID(currentState);
            if (!existingStates.contains(id)) {
                existingStates.add(id);
                uniqueStates.add(currentState);
            }
        }
        return uniqueStates;
    }


    @Nonnull
    @Override
    public Move pickMove(@Nonnull Board board, Pair<Long, TimeUnit> timeoutPair) {
        var moves = board.getAvailableMoves().asList();
        int mrXSource;
        List<Board.GameState> out = new ArrayList<>();
        Board.GameState gameState = (Board.GameState) board;
        Move bestMove = moves.get(0);
        double maxScore = Double.NEGATIVE_INFINITY;

        double alpha = Double.NEGATIVE_INFINITY;
        double beta = Double.POSITIVE_INFINITY;
        for(Move move : board.getAvailableMoves()){
            mrXSource = move.source();
            int mrXlocation = move.accept(new Move.Visitor<Integer>() {
                @Override
                public Integer visit(Move.SingleMove move) {return move.destination;}
                @Override
                public Integer visit(Move.DoubleMove move) {return move.destination2;}
            });
            /*Overall, when depth is set to 2, the actual depth of the AI is 3, since we call minimax on all available
            * moves (these are the children nodes of the root node)*/
            double currScore = miniMax(gameState.advance(move), 2, false, alpha, beta, mrXlocation);
            //This is to prevent mrX from staying in the same position using doubleMoves
            if(mrXlocation == mrXSource){
                currScore -= 100;
            }
            if(currScore > maxScore){
                maxScore = currScore;
                bestMove = move;
            }
            if(currScore >= alpha){
                alpha = currScore;
            }
            if(beta <= alpha){
                break;
            }

        }
        return bestMove;
    }
}
