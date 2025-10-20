package uk.ac.bris.cs.scotlandyard.model;

import com.google.common.collect.ImmutableList;

import javax.annotation.Nonnull;

import com.google.common.collect.ImmutableSet;
import uk.ac.bris.cs.scotlandyard.model.ScotlandYard.Factory;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * cw-model
 * Stage 2: Complete this class
 */
public final class MyModelFactory implements Factory<Model> {

	@Nonnull @Override public Model build(GameSetup setup,
	                                      Player mrX,
	                                      ImmutableList<Player> detectives) {
		// TODO
		return new MyModel(setup, mrX, detectives);
	}
	private final class MyModel implements Model{
		private Board.GameState gameState;
		private GameSetup setup;
		private Player mrX;
		ImmutableList<Player> detectives;
		private List<Observer> observerList;
		private MyModel(GameSetup setup, Player mrX, ImmutableList<Player> detectives){
			this.setup = setup;
			this.mrX = mrX;
			this.detectives = detectives;
			this.observerList = new ArrayList<>();
			this.gameState = new MyGameStateFactory().build(setup, mrX, detectives);
		}


		@Nonnull
		@Override
		public Board getCurrentBoard() {
			return gameState;
		}

		@Override
		public void registerObserver(@Nonnull Observer observer) {
			if(observer.equals(null)) throw new NullPointerException("Observer is null");
			if(observerList.contains(observer)) throw new IllegalArgumentException("Observer already in list");
			observerList.add(observer);
		}

		@Override
		public void unregisterObserver(@Nonnull Observer observer) {
			if(observer.equals(null)) throw new NullPointerException("Observer is null");
			if(!observerList.contains(observer)) throw new IllegalArgumentException("Observer not in list");
			observerList.remove(observer);
		}

		@Nonnull
		@Override
		public ImmutableSet<Observer> getObservers() {

			return ImmutableSet.copyOf(observerList);
		}

		@Override
		public void chooseMove(@Nonnull Move move) {
			gameState = gameState.advance(move);
			if(!gameState.getWinner().isEmpty()){
				for(Observer observer : observerList){
					observer.onModelChanged(gameState, Observer.Event.GAME_OVER);
				}
			}
			else{
				for(Observer observer : observerList){
					observer.onModelChanged(gameState, Observer.Event.MOVE_MADE);
				}
			}

		}
	}
}
