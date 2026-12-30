package org.uma.ed.datastructures.graph;

import java.util.StringJoiner;
import org.uma.ed.datastructures.dictionary.Dictionary;
import org.uma.ed.datastructures.dictionary.Dictionary.Entry;
import org.uma.ed.datastructures.dictionary.JDKHashDictionary;
import org.uma.ed.datastructures.set.HashSet;
import org.uma.ed.datastructures.set.Set;

/**
 * An implementation of the {@link DiGraph} interface using an adjacency list representation.
 * <p>
 * The adjacency list is stored in a {@link Dictionary}, where each key is a vertex,
 * and the corresponding value is a {@link Set} of its successor vertices (i.e., the
 * vertices reachable via a direct outgoing edge).
 * <p>
 * This representation is efficient for sparse graphs.
 *
 * @param <V> The type of the vertices in the graph.
 *
 * @author Pepe Gallardo, Data Structures, Grado en Informática. UMA.
 */
public class DictionaryDiGraph<V> implements DiGraph<V> {

	/**
	 * The core data structure: a dictionary mapping each vertex to its set of successors.
	 */
	private final Dictionary<V, Set<V>> successorsOf;

	/**
	 * Constructs an empty {@code DictionaryDiGraph}.
	 */
	public DictionaryDiGraph() {
		this.successorsOf = JDKHashDictionary.empty();
	}

	/**
	 * Creates an empty directed graph.
	 *
	 * @param <V> Type for vertices in the graph.
	 * @return An empty {@code DictionaryDiGraph}.
	 */
	public static <V> DictionaryDiGraph<V> empty() {
		return new DictionaryDiGraph<>();
	}

	/**
	 * Creates a new {@code DictionaryDiGraph} with a given set of vertices and edges.
	 *
	 * @param <V>      The type for vertices.
	 * @param vertices The initial set of vertices.
	 * @param edges    The initial set of directed edges.
	 * @return A new {@code DictionaryDiGraph} populated with the given data.
	 */
	public static <V> DictionaryDiGraph<V> of(
		Set<V> vertices,
		Set<DiEdge<V>> edges
	) {
		DictionaryDiGraph<V> diGraph = new DictionaryDiGraph<>();
		for (V vertex : vertices) {
			diGraph.addVertex(vertex);
		}
		for (DiEdge<V> edge : edges) {
			diGraph.addDiEdge(edge.source(), edge.destination());
		}
		return diGraph;
	}

	/**
	 * Creates a new {@code DictionaryDiGraph} that is a copy of the given directed graph.
	 *
	 * @param <V>     The type for vertices.
	 * @param diGraph The directed graph to be copied.
	 * @return A new {@code DictionaryDiGraph} with the same vertices and edges.
	 */
	public static <V> DictionaryDiGraph<V> copyOf(DiGraph<V> diGraph) {
		return of(diGraph.vertices(), diGraph.edges());
	}

	@Override
	public boolean isEmpty() {
		return successorsOf.isEmpty();
	}

	@Override
	public void addVertex(V vertex) {
		if (!successorsOf.isDefinedAt(vertex)) {
			successorsOf.insert(vertex, new HashSet<>());
		}
	}

	private void checkVertex(V vertex, String func) {
		if (!successorsOf.isDefinedAt(vertex)) {
			throw new GraphException(
				func + ": vertex " + vertex.toString() + " is not in the graph."
			);
		}
	}

	private void checkVertex(V vertex, String func, String type) {
		if (!successorsOf.isDefinedAt(vertex)) {
			throw new GraphException(
				func +
					": " +
					type +
					" vertex " +
					vertex.toString() +
					" is not in the graph."
			);
		}
	}

	private void checkPairVertex(V vertex1, V vertex2, String func) {
		checkVertex(vertex1, func, "source");
		checkVertex(vertex2, func, "destination");
	}

	@Override
	public void addDiEdge(V source, V destination) {
		checkPairVertex(source, destination, "addDiEdge");
		successorsOf.valueOf(source).insert(destination);
	}

	@Override
	public void deleteDiEdge(V source, V destination) {
		checkPairVertex(source, destination, "deleteDiEdge");
		successorsOf.valueOf(source).delete(destination);
	}

	@Override
	public void deleteVertex(V vertex) {
		checkVertex(vertex, "deleteVertex");
		for (Set<V> vals : successorsOf.values()) {
			vals.delete(vertex);
		}
		successorsOf.delete(vertex);
	}

	@Override
	public Set<V> vertices() {
		Set<V> res = new HashSet<>();
		for (V v : successorsOf.keys()) {
			res.insert(v);
		}
		return res;
	}

	@Override
	public Set<DiEdge<V>> edges() {
		Set<DiEdge<V>> res = new HashSet<>();
		for (Entry<V, Set<V>> entry : successorsOf.entries()) {
			for (V dest : entry.value()) {
				res.insert(new DiEdge<V>(entry.key(), dest));
			}
		}
		return res;
	}

	@Override
	public int numberOfVertices() {
		return successorsOf.size();
	}

	@Override
	public int numberOfEdges() {
		int res = 0;
		for (Set<V> out : successorsOf.values()) {
			res += out.size();
		}
		return res;
	}

	@Override
	public Set<V> successors(V source) {
		checkVertex(source, "successors");
		return successorsOf.valueOf(source);
	}

	@Override
	public Set<V> predecessors(V destination) {
		checkVertex(destination, "predecessors");
		Set<V> res = new HashSet<>();
		for (Entry<V, Set<V>> entry : successorsOf.entries()) {
			if (entry.value().contains(destination)) {
				res.insert(entry.key());
			}
		}
		return res;
	}

	@Override
	public int inDegree(V vertex) {
		checkVertex(vertex, "inDegree");
		return predecessors(vertex).size();
	}

	@Override
	public int outDegree(V vertex) {
		checkVertex(vertex, "outDegree");
		return successors(vertex).size();
	}

	@Override
	public String toString() {
		String className = getClass().getSimpleName();

		StringJoiner verticesSJ = new StringJoiner(", ", "vertices(", ")");
		for (V vertex : this.vertices()) {
			verticesSJ.add(vertex.toString());
		}

		StringJoiner edgesSJ = new StringJoiner(", ", "edges(", ")");
		for (DiEdge<V> edge : this.edges()) {
			edgesSJ.add(edge.toString());
		}

		StringJoiner sj = new StringJoiner(", ", className + "(", ")");
		sj.add(verticesSJ.toString());
		sj.add(edgesSJ.toString());
		return sj.toString();
	}
}
