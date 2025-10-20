package uk.ac.bris.cs.scotlandyard.ui.ai;

import java.util.Optional;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nonnull;
import io.atlassian.fugue.Pair;
import uk.ac.bris.cs.scotlandyard.model.*;

public class LookAhead implements Ai {

	@Nonnull @Override public String name() { return "LookAheadAI"; }

    /*
    This function takes a certain move and calculates its score,
    where a higher score meaning a move will give MrX a more favorable position.
    */
	public Integer calculateDistanceScore(Board board, Move move){
		int distanceScore = 0;
		int distanceFromDet;

		for(Piece player : board.getPlayers()){
			if(player.isDetective()){
				Optional<Integer> detLocation = board.getDetectiveLocation((Piece.Detective) player);
				/*We use the visitor pattern here, since we have to calculate the moveScore differently
				* depending on whether the move is a single or a double move*/
				distanceFromDet = move.accept(new Move.Visitor<Integer>() {

					@Override
					public Integer visit(Move.SingleMove move) {
						int distanceFromDet = 0;
						int[] dist = BFS.FindDistance(board, move.destination);
						if(detLocation.isPresent()){
							//This gets the distance between the detective and the destination of the considered move
							distanceFromDet = dist[detLocation.get()];

							/*If distance from a detective is 1, it means that if that detective plays the optimal move,
							 then MrX will lose, so assign this move an incredibly low score thus it is unlikely to get chosen */
							if(distanceFromDet == 1){
								distanceFromDet = -100;
							}

						}
						return  distanceFromDet;
					}

					@Override
					public Integer visit(Move.DoubleMove move) {
						int distanceFromDet = 0;
						int[] dist = BFS.FindDistance(board, move.destination2);
						if(detLocation.isPresent()){

							distanceFromDet = dist[detLocation.get()];
							if(distanceFromDet == 1){
								distanceFromDet = -100;
							}
							//Discourages MrX from using double moves to remain at its current location.
							if(move.destination2 == move.source()){
								distanceFromDet += -10;
							}
						}
						return  distanceFromDet;
					}
				});
				//We add the distance from each detective to find the total score.
				distanceScore += distanceFromDet;
			}
		}
		//Higher the total score, the further MrX is from the detectives.
		return distanceScore;
	}

	public Integer CalculateTicketScore(Board board, Move move){

		/*Tickets are given points according to their usefulness and scarcity, this makes it so
		* useful tickets such as double and secret tickets are not wasted if a similar move could
		* be done with other tickets*/

		int ticketScore = 0;

		int taxiPoint = 1;
		int busPoint = 1;
		int metroPoint = 1;
		int secretPoint = 4;
		int doublePoint = 10;

		for(ScotlandYard.Ticket ticket : move.tickets()){
			switch (ticket){
				case TAXI -> ticketScore += taxiPoint;
				case BUS -> ticketScore += busPoint;
				case UNDERGROUND -> ticketScore += metroPoint;
				case SECRET -> ticketScore += secretPoint;
				case DOUBLE -> ticketScore += doublePoint;
			}

		}
		//Higher the score, the more costly, thus the less favorable the move is.
		return ticketScore;
	}

	private Double calculateTotalScore(Board board, Move move, double distMult, double ticketMult){
		/*Weights are attached to each score type, by changing these weights, you can change the behaviour of
		* the AI, for example if ticket score weight is increased the AI will prefer moves that save powerful
		* tickets such as double more, and only do them when it's very useful.*/

		return distMult * calculateDistanceScore(board, move) - ticketMult * CalculateTicketScore(board, move);
	}


	@Nonnull @Override public Move pickMove(
			@Nonnull Board board,
			Pair<Long, TimeUnit> timeoutPair) {
		var moves = board.getAvailableMoves().asList();
		double highestScore = 0;
		double currScore;
		//Best move is initially set to a random move.
		Move bestMove = moves.get(new Random().nextInt(moves.size()));

		//We calculate the score for each move and then set the bestMove to the move with the highest score
		for(var move : moves){
			currScore = calculateTotalScore(board, move, 1, 0.1);
			if(currScore > highestScore){
				highestScore = currScore;
				bestMove = move;
			}
		}
		return bestMove;
	}
}
