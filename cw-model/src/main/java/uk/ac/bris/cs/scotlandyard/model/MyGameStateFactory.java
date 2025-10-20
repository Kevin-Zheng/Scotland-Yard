package uk.ac.bris.cs.scotlandyard.model;

import com.google.common.collect.ImmutableList;
import java.util.*;
import javax.annotation.Nonnull;

import com.google.common.collect.ImmutableSet;
import uk.ac.bris.cs.scotlandyard.model.Board.GameState;
import uk.ac.bris.cs.scotlandyard.model.Move.*;
import uk.ac.bris.cs.scotlandyard.model.Piece.*;
import uk.ac.bris.cs.scotlandyard.model.ScotlandYard.*;
import java.util.Optional;

/**
 * cw-model
 * Stage 1: Complete this class
 */
public final class MyGameStateFactory implements Factory<GameState> {
	@Nonnull
	@Override public GameState build(
			GameSetup setup,
			Player mrX,
			ImmutableList<Player> detectives) {

		return new MyGameState(setup, ImmutableSet.of(MrX.MRX), ImmutableList.of(), mrX, detectives);
	}
	private final class MyGameState implements GameState {
		private GameSetup setup;
		private ImmutableSet<Piece> remaining;
		private ImmutableList<LogEntry> log;
		private Player mrX;
		private List<Player> detectives;
		private ImmutableSet<Move> moves;
		private ImmutableSet<Piece> winner;

		private MyGameState(
				final GameSetup setup,
				final ImmutableSet<Piece> remaining,
				final ImmutableList<LogEntry> log,
				final Player mrX,
				final List<Player> detectives){
			this.setup = setup;
			this.remaining = remaining;
			this.log = log;
			this.mrX = mrX;
			this.detectives = detectives;
			this.winner = ImmutableSet.of();
			this.moves = getAvailableMoves();

			if(setup.moves.isEmpty()) throw new IllegalArgumentException("Moves is empty!");
			if(mrX == null) throw new NullPointerException("MrX is null");
			if(detectives == null) throw new NullPointerException("Detectives is null");
			if(!mrX.isMrX()) throw new IllegalArgumentException("No MrX present in game");
			for(Player detective : detectives){
				if(detective.isMrX()) throw new IllegalArgumentException("Illegal");
				if(detective.has(Ticket.SECRET)) throw new IllegalArgumentException("Detectives have secret ticket");
				if(detective.has(Ticket.DOUBLE)) throw new IllegalArgumentException("Detectives have double ticket");
			}
			for(Player detective1 : detectives){
				for(Player detective2 : detectives){
					if(detective1.equals(detective2)  && !(detective1 == detective2)){
						throw new IllegalArgumentException("Duplicate detectives present");
					}
				}
			}
			for(Player detective1 : detectives){
				for(Player detective2 : detectives){
					if(detective1.location() == detective2.location()  && !(detective1 == detective2)){
						throw new IllegalArgumentException("2 detectives are in the same location");
					}
				}
			}
			if(setup.graph.nodes().isEmpty()) throw new IllegalArgumentException("Empty graph");
			winner = ImmutableSet.of(); //Creates an empty set


		}
		@Nonnull
		@Override
		public Optional<Integer> getDetectiveLocation(Detective detective) {
			for(Player dec : detectives){
				if(detective.equals(dec.piece())) return Optional.of(dec.location());
			}
			return Optional.empty();
		}
		@Nonnull
		@Override
		public Optional<TicketBoard> getPlayerTickets(Piece piece) {
			if(piece.isMrX()){
				TicketBoard ticketBoard = new TicketBoard() {
					@Override
					public int getCount(@Nonnull Ticket ticket) {
						return  mrX.tickets().get(ticket);
					}
				};
				return Optional.of(ticketBoard);

			}
			else{
				for(Player dec : detectives){
					if(piece.equals(dec.piece())){
						TicketBoard ticketBoard = new TicketBoard() {
							@Override
							public int getCount(@Nonnull Ticket ticket) {
								return  dec.tickets().get(ticket);
							}
						};
						return Optional.of(ticketBoard);
					}

				}
				return Optional.empty();
			}
		}
		@Nonnull
		@Override
		public ImmutableList<LogEntry> getMrXTravelLog() {
			return log;
		}
		@Nonnull
		@Override
		public ImmutableSet<Piece> getWinner() {
			Set<Piece> winners = new HashSet<>();
			Set<Piece> tempSet = new HashSet<>();
			boolean detectivesWin = false;
			//A detective finish a move on the same station as Mr X.

			//Test if detectives have won:

			//Tests whether MrX is captured
			for(Player detective : detectives){
				if(detective.location() == mrX.location()){
					detectivesWin = true;
					break;
				}
			}

			//Tests whether MrX is cornered
			if(moves.isEmpty() && remaining.contains(mrX.piece())){
				detectivesWin = true;
				remaining = ImmutableSet.copyOf(tempSet);
			}

			

			//Tests whether MrX has won:
			//Tests whether log is filled
			if(log.size() == setup.moves.size()){
				winners.add(mrX.piece());
				remaining = ImmutableSet.copyOf(tempSet);
			}
			//Tests whether detectives have nowhere to go
			boolean mrXWin = false;
			int sumOfTickets = 0;
			for(Player detective : detectives){
				for(var value : detective.tickets().values()){
					sumOfTickets += value;
				}
			}
			if (sumOfTickets == 0) {
				mrXWin = true;
			}
			if(mrXWin){
				winners.add(mrX.piece());
				remaining = ImmutableSet.copyOf(tempSet);
			}
			if (detectivesWin){
				for (Player detective : detectives){
					winners.add(detective.piece());
				}
				remaining = ImmutableSet.copyOf(tempSet);
			}
			return ImmutableSet.copyOf(winners);
		}
		@Nonnull
		@Override
		public ImmutableSet<Move> getAvailableMoves() {
			Set<Move> availableMoves = new HashSet<>();
			for (Player detective : detectives){
				if (remaining.contains(detective.piece())){
					availableMoves.addAll(makeMoves(setup, detectives, detective, detective.location()));
				}
			}
			if (remaining.contains(MrX.MRX)){
				availableMoves.addAll(makeMoves(setup, detectives, mrX, mrX.location()));
			}
			return ImmutableSet.copyOf(availableMoves);
		}
		@Nonnull
		@Override public GameSetup getSetup() {
			return setup;
		}
		@Nonnull
		@Override  public ImmutableSet<Piece> getPlayers() {
			Set<Piece> allPieces = new HashSet<>();
			for(Player detective : detectives){
				allPieces.add(detective.piece());
			}
			allPieces.add(mrX.piece());
			return ImmutableSet.copyOf(allPieces); //We make an immutable copy of our mutable set
		}

		@Override public GameState advance(Move move) {
			Set<Piece> init = new HashSet<>(getPlayers());

			if(!moves.contains(move)) throw new IllegalArgumentException("Illegal move: "+move);
			GameState newGameState = move.accept(new Visitor<GameState>() {
				@Override
				public GameState visit(SingleMove move) {
					Set<Piece> remainingPieces;
					remainingPieces = new HashSet<>(remaining);
					if(move.commencedBy().isMrX()){
						List<LogEntry> mutable = new ArrayList<>(log);
						if(!setup.moves.get(log.size())){
							mutable.add(LogEntry.hidden(move.ticket));
						}
						else{
							mutable.add(LogEntry.reveal(move.ticket, move.destination));
						}
						mrX = mrX.at(move.destination);
						mrX = mrX.use(move.ticket);
						remainingPieces.remove(mrX.piece());
						remaining = ImmutableSet.copyOf(remainingPieces);
						log = ImmutableList.copyOf(mutable);
						if (remaining.isEmpty()){
							init.remove(mrX.piece());
							remaining = ImmutableSet.copyOf(init);
						}
						return new MyGameState(setup, remaining,
								log, mrX, detectives);
					}
					else{
						Player newPlayer;
						List<Player> newDetectives = new ArrayList<>(detectives);
						for(Player detective : detectives){
							if(detective.piece().equals(move.commencedBy())){
								newPlayer = detective.at(move.destination);
								newPlayer = newPlayer.use(move.ticket);
								mrX = mrX.give(move.ticket);
								remainingPieces.remove(detective.piece());
								newDetectives.remove(detective);
								newDetectives.add(newPlayer);
							}
						}
						remaining = ImmutableSet.copyOf(remainingPieces);
						if (remaining.isEmpty() || getAvailableMoves().isEmpty()){
							Set<Piece> mrXlist = new HashSet<>();
							mrXlist.add(mrX.piece());
							remaining = ImmutableSet.copyOf(mrXlist);
						}
						detectives = newDetectives;
						return new MyGameState(setup, remaining, log, mrX, detectives);
					}
				}



				@Override
				public GameState visit(DoubleMove move) {
					List<LogEntry> mutable = new ArrayList<>(log);
					Set<Piece> remainingPieces = new HashSet<>(getPlayers());
					mrX = mrX.use(move.tickets());
						mrX = mrX.at(move.destination2);
						for (Ticket ticket : move.tickets()){
							if (!ticket.equals(Ticket.DOUBLE)){
								if(!setup.moves.get(mutable.size())){
									mutable.add(LogEntry.hidden(ticket));
								}
								else{
									if (ticket == move.ticket2){
										mutable.add(LogEntry.reveal(ticket, move.destination2));
									}else {
										mutable.add(LogEntry.reveal(ticket, move.destination1));
									}
								}
							}
						}
						remainingPieces.remove(mrX.piece());
						remaining = ImmutableSet.copyOf(remainingPieces);
					if (remaining.isEmpty()){
						init.remove(mrX.piece());
						remaining = ImmutableSet.copyOf(init);
					}
						log = ImmutableList.copyOf(mutable);
						return new MyGameState(setup, remaining,
										log, mrX, detectives);
				}
			});
			return newGameState;
		}

		private static Set<Integer> findPossibleLocations(GameSetup setup, List<Player> detectives,  int source){
			Set<Integer> possibleLocations = new HashSet<>();
			for(int destination : setup.graph.adjacentNodes(source)) {
				possibleLocations.add(destination);
				for(Player detective : detectives){
					if(detective.location() == destination){
						possibleLocations.remove(destination);

					}
				}
				//  if the location is occupied, don't add to the collection of moves to return
			}

			return possibleLocations;
		}

		private static Set<Move> makeMoves(GameSetup setup, List<Player> detectives, Player player, int source){

			Set<Move> moves = new HashSet<>();
			Set<Integer> possibleLocations = findPossibleLocations(setup, detectives, source);

			for(Integer location : possibleLocations){
				for(Transport t : setup.graph.edgeValueOrDefault(source, location, ImmutableSet.of()) ) {

					if(player.has(Ticket.SECRET)){
						moves.add(new SingleMove(player.piece(),source, Ticket.SECRET, location));
					}

					if(player.has(t.requiredTicket())){
						moves.add(new SingleMove(player.piece(),source, t.requiredTicket(), location));
					}

					if(player.has(Ticket.DOUBLE) && setup.moves.size() > 1){
						Set<Integer> possibleLocations2 = findPossibleLocations(setup, detectives, location);
						for(int location2 : possibleLocations2){
							for(Transport t2 : setup.graph.edgeValueOrDefault(location, location2, ImmutableSet.of())){
								if(player.has(t.requiredTicket())){
									Player newPlayer = player.use(t.requiredTicket());
									if(newPlayer.has(t2.requiredTicket())){
										moves.add(new DoubleMove(player.piece(), source, t.requiredTicket(), location, t2.requiredTicket(), location2));
									}
									if(newPlayer.has(Ticket.SECRET)){
										moves.add(new DoubleMove(player.piece(), source, t.requiredTicket(), location, Ticket.SECRET, location2));
									}
								}
								if(player.has(Ticket.SECRET)){
									Player newPlayer = player.use(Ticket.SECRET);
									if(newPlayer.has(t2.requiredTicket())){
										moves.add(new DoubleMove(player.piece(), source, Ticket.SECRET, location, t2.requiredTicket(), location2));
									}
									if(newPlayer.has(Ticket.SECRET)){
										moves.add(new DoubleMove(player.piece(), source, Ticket.SECRET, location, Ticket.SECRET, location2));
									}
								}
							}
						}
					}
				}

			}

			return moves;
			// TODO return the collection of moves
		}

    }
}
