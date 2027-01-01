package org.uma.ed.datastructures.graph;

import org.uma.ed.datastructures.dictionary.Dictionary;
import org.uma.ed.datastructures.dictionary.HashDictionary;
import org.uma.ed.datastructures.dictionary.JDKHashDictionary;
import org.uma.ed.datastructures.graph.WeightedGraph.Successor;
import org.uma.ed.datastructures.list.JDKArrayList;
import org.uma.ed.datastructures.list.List;
import org.uma.ed.datastructures.priorityqueue.JDKPriorityQueue;
import org.uma.ed.datastructures.priorityqueue.PriorityQueue;
import org.uma.ed.datastructures.set.HashSet;
import org.uma.ed.datastructures.set.JDKHashSet;
import org.uma.ed.datastructures.set.Set;
import org.uma.ed.datastructures.tuple.Tuple2;

/**
 * A utility class for computing shortest paths in a weighted graph using Dijkstra's algorithm.
 * <p>
 * Dijkstra's algorithm finds the shortest paths from a single source vertex to all other
 * vertices in a graph with non-negative edge weights.
 * <p>
 * This specific implementation maintains two sets of vertices:
 * <ul>
 *     <li>A set of vertices for which the shortest path has already been finalized.</li>
 *     <li>A set of vertices that have not yet been finalized.</li>
 * </ul>
 * In each step, it considers all possible "extensions" (edges) from the finalized set to the
 * unfinalized set, chooses the one that results in the shortest total path, and moves the
 * destination vertex of that extension to the finalized set.
 *
 * @author Pepe Gallardo, Data Structures, Grado en Informática. UMA.
 */
public final class Dijkstra {

	/**
	 * Private constructor to prevent instantiation of this utility class.
	 */
	private Dijkstra() {
		throw new UnsupportedOperationException(
			"This is a utility class and cannot be instantiated"
		);
	}

	/**
	 * Represents a potential shortest path "extension" from a vertex in the known set
	 * to an undiscovered vertex. Implements {@code Comparable} to be used in a priority queue.
	 */
	private record Extension<V>(
		V source,
		V destination,
		Integer totalCost
	) implements Comparable<Extension<V>> {
		@Override
		public int compareTo(Extension<V> that) {
			return this.totalCost.compareTo(that.totalCost);
		}

		static <V> Extension<V> of(V source, V destination, Integer totalCost) {
			return new Extension<>(source, destination, totalCost);
		}
	}

	/**
	 * Computes the costs of the shortest paths from a source vertex to all other vertices.
	 * <p>
	 * Note: This algorithm assumes all edge weights are non-negative.
	 *
	 * @param <V>           the type of the vertices.
	 * @param weightedGraph the weighted graph.
	 * @param source        the source vertex.
	 * @return a {@code Dictionary} mapping reachable vertices to their shortest path costs.
	 */
	public static <V> Dictionary<V, Integer> dijkstra(
		WeightedGraph<V, Integer> weightedGraph,
		V source
	) {
		for(WeightedEdge<V, Integer> wg : weightedGraph.edges()) {
			if(wg.weight() < 0) {
				throw new IllegalArgumentException("negative weight on edge");
			}
		}
		Dictionary<V, Integer> res = new HashDictionary<>();
		Set<V> finalized = new JDKHashSet<>();
		PriorityQueue<Extension<V>> queue = JDKPriorityQueue.empty();
		queue.enqueue(new Extension<V>(null, source, 0));
		while(!queue.isEmpty()) {
			Extension<V> temp = queue.first();
			queue.dequeue();
			if(!finalized.contains(temp.destination)) {
				finalized.insert(temp.destination);
				res.insert(temp.destination, temp.totalCost());
				for(Successor<V, Integer> suck: weightedGraph.successors(temp.destination)) {
					if(!finalized.contains(suck.vertex())) {
						queue.enqueue(
							new Extension<V>(
								temp.destination,
								suck.vertex(),
								temp.totalCost() + suck.weight()
							)
						);
					}
				}
			}
		}
		return res;
	}

	/**
	 * A version of Extension that also carries the full path from the source.
	 */
	private record PathExtension<V>(
		V source,
		V destination,
		Integer totalCost,
		List<V> path
	) implements Comparable<PathExtension<V>> {
		@Override
		public int compareTo(PathExtension<V> that) {
			return this.totalCost.compareTo(that.totalCost);
		}

		static <V> PathExtension<V> of(
			V source,
			V destination,
			Integer totalCost,
			List<V> path
		) {
			return new PathExtension<>(source, destination, totalCost, path);
		}
	}

	/**
	 * Computes the shortest paths (costs and vertex sequences) from a source vertex to all other vertices.
	 *
	 * @param <V>           the type of the vertices.
	 * @param weightedGraph the weighted graph.
	 * @param source        the source vertex.
	 * @return a {@code Dictionary} mapping reachable vertices to a pair containing the
	 *         minimum cost and the list of vertices in the shortest path.
	 */
	public static <V> Dictionary<V, Tuple2<Integer, List<V>>> dijkstraPaths(
		WeightedGraph<V, Integer> weightedGraph,
		V source
	) {
		for(WeightedEdge<V, Integer> wg : weightedGraph.edges()) {
			if(wg.weight() < 0) {
				throw new IllegalArgumentException("negative weight on edge");
			}
		}

		Dictionary<V, Tuple2<Integer, List<V>>> tree = new HashDictionary<>();
		Set<V> finalized = new JDKHashSet<>();
		PriorityQueue<PathExtension<V>> queue = JDKPriorityQueue.empty();
		queue.enqueue(PathExtension.of(null, source, 0, JDKArrayList.of(source)));
		while(!queue.isEmpty()) {
			PathExtension<V> temp = queue.first();
			queue.dequeue();
			if(!finalized.contains(temp.destination)) {
				finalized.insert(temp.destination);
				tree.insert(temp.destination, Tuple2.of(temp.totalCost(), temp.path()));
				for(Successor<V, Integer> suck: weightedGraph.successors(temp.destination)) {
					if(!finalized.contains(suck.vertex())) {
						List<V> path = JDKArrayList.copyOf(temp.path());
						path.append(suck.vertex());
						queue.enqueue(
							PathExtension.of(
								temp.destination,
								suck.vertex(),
								temp.totalCost() + suck.weight(),
								path
							)
						);
					}
				}
			}
		}
		return tree;
	}
}
