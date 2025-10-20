import com.google.common.collect.ImmutableList;
import uk.ac.bris.cs.scotlandyard.model.Board.GameState;
import uk.ac.bris.cs.scotlandyard.model.Model;
import uk.ac.bris.cs.scotlandyard.model.MyGameStateFactory;
import uk.ac.bris.cs.scotlandyard.model.MyModelFactory;
import uk.ac.bris.cs.scotlandyard.model.ScotlandYard.Factory;

import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.Map.Entry;
import java.util.function.Supplier;

/**
 * NOTE: TAKEN FROM THE COURSEWORK SKELETON CODE DIRECTLY.
 */
public class ModelFactories {

	/**
	 * @return factories that will be used throughout the parameterised tests.
	 */
	public static ImmutableList<
			Entry<
					Supplier<Factory<GameState>>,
					Supplier<Factory<Model>>
					>
			> factories() {
		return ImmutableList.of(
				new SimpleImmutableEntry<>(MyGameStateFactory::new, MyModelFactory::new));
	}


}
