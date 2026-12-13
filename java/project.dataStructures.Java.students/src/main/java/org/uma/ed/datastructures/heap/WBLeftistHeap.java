package org.uma.ed.datastructures.heap;

import java.util.Comparator;
import org.uma.ed.datastructures.list.JDKArrayList;

/**
 * An implementation of the {@link Heap} interface using a weight-biased leftist heap.
 * <p>
 * A weight-biased leftist heap is a type of mergeable heap implemented as a binary tree.
 * It maintains two key properties:
 * <ol>
 *     <li><b>Min-Heap Property:</b> The element in any node is less than or equal to the
 *         elements in its children.</li>
 *     <li><b>Weight-Biased Leftist Property:</b> For any node, the weight (number of nodes)
 *         of its left subtree is greater than or equal to the weight of its right subtree.</li>
 * </ol>
 * The leftist property ensures that the right spine of the tree is short, which guarantees
 * that the core {@code merge} operation has a logarithmic time complexity O(log n).
 *
 * @param <T> Type of elements in heap.
 *
 * @author Pepe Gallardo, Data Structures, Grado en Informática. UMA.
 */
public class WBLeftistHeap<T> implements Heap<T> {

	/**
	 * Internal class representing a node in the leftist heap tree.
	 */
	private static final class Node<E> {

		E element;
		int weight; // The number of nodes in the subtree rooted at this node.
		Node<E> left, right;

		Node(E element, int weight, Node<E> left, Node<E> right) {
			this.element = element;
			this.weight = weight;
			this.left = left;
			this.right = right;
		}

		// Constructor for a singleton node (a leaf).
		Node(E element) {
			this(element, 1, null, null);
		}
	}

	/*
	 * INVARIANT:
	 * - Min-Heap Property: For any node, its element is <= its children's elements.
	 * - Weight-Biased Leftist Property: For any node `x`, `weight(x.left) >= weight(x.right)`.
	 *   This keeps the right spine short.
	 */

	/**
	 * Comparator used to order elements in the heap.
	 */
	private final Comparator<T> comparator;

	/**
	 * Reference to the root node of this heap.
	 */
	private Node<T> root;

	/**
	 * Private constructor for internal use.
	 */
	private WBLeftistHeap(Comparator<T> comparator, Node<T> root) {
		this.comparator = comparator;
		this.root = root;
	}

	/**
	 * Constructs an empty {@code WBLeftistHeap} with a specified comparator.
	 * <p> Time complexity: O(1)
	 */
	public WBLeftistHeap(Comparator<T> comparator) {
		this(comparator, null);
	}

	/**
	 * Creates an empty {@code WBLeftistHeap} with a specified comparator.
	 * <p> Time complexity: O(1)
	 */
	public static <T> WBLeftistHeap<T> empty(Comparator<T> comparator) {
		return new WBLeftistHeap<>(comparator);
	}

	/**
	 * Creates an empty {@code WBLeftistHeap} with natural ordering.
	 * <p> Time complexity: O(1)
	 */
	public static <T extends Comparable<? super T>> WBLeftistHeap<T> empty() {
		return new WBLeftistHeap<T>(Comparator.naturalOrder());
	}

	/**
	 * Creates a new {@code WBLeftistHeap} from the given elements using an efficient O(n) batch-build algorithm.
	 * <p> Time complexity: O(n)
	 */
	@SafeVarargs
	public static <T> WBLeftistHeap<T> of(
		Comparator<T> comparator,
		T... elements
	) {
		JDKArrayList<Node<T>> nodes = new JDKArrayList<>(elements.length);
		for (T element : elements) {
			nodes.append(new Node<>(element));
		}
		return merge(comparator, nodes);
	}

	/**
	 * Creates a new {@code WBLeftistHeap} from the given elements with natural ordering.
	 * <p> Time complexity: O(n)
	 */
	@SafeVarargs
	public static <T extends Comparable<? super T>> WBLeftistHeap<T> of(
		T... elements
	) {
		return of(Comparator.naturalOrder(), elements);
	}

	/**
	 * Creates a new {@code WBLeftistHeap} from an iterable using an efficient O(n) batch-build algorithm.
	 * <p> Time complexity: O(n)
	 */
	public static <T> WBLeftistHeap<T> from(
		Comparator<T> comparator,
		Iterable<T> iterable
	) {
		JDKArrayList<Node<T>> nodes = new JDKArrayList<>();
		for (T element : iterable) {
			nodes.append(new Node<>(element));
		}
		return merge(comparator, nodes);
	}

	/**
	 * Creates a new {@code WBLeftistHeap} from an iterable with natural ordering.
	 * <p> Time complexity: O(n)
	 */
	public static <T extends Comparable<? super T>> WBLeftistHeap<T> from(
		Iterable<T> iterable
	) {
		return from(Comparator.naturalOrder(), iterable);
	}

	/**
	 * Helper method to build a heap from a list of singleton nodes in O(n).
	 */
	private static <T> WBLeftistHeap<T> merge(
		Comparator<T> comparator,
		JDKArrayList<Node<T>> nodes
	) {
		WBLeftistHeap<T> res = new WBLeftistHeap<>(comparator);
		if (nodes.isEmpty()) {
			return res;
		}
		while (nodes.size() > 1) {
			JDKArrayList<Node<T>> nextRound = JDKArrayList.empty();
			int i = 0;
			while (i < nodes.size() - 1) {
				nextRound.append(res.merge(nodes.get(i), nodes.get(i + 1)));
				i += 2;
			}
			if (i == nodes.size() - 1) {
				nextRound.append(nodes.get(i));
			}
			nodes = nextRound;
		}
		res.root = nodes.get(0);
		return res;
	}

	/**
	 * Creates a new {@code WBLeftistHeap} containing the same elements as the given heap.
	 * <p> Time complexity: O(n)
	 */
	public static <T> WBLeftistHeap<T> copyOf(WBLeftistHeap<T> that) {
		return new WBLeftistHeap<>(that.comparator, copyOf(that.root));
	}

	private static <T> Node<T> copyOf(Node<T> node) {
		if (node == null) return node;
		return new Node<T>(
			node.element,
			node.weight,
			copyOf(node.left),
			copyOf(node.right)
		);
	}

	/**
	 * Returns whether a node verifies the LP and HOP
	 * @param <T> The type of element
	 * @param node The node to check
	 * @return A boolean indicating the mentioned
	 */
	private static <T> boolean verifiesProperty(Node<T> node) {
		return weight(node.left) >= weight(node.right);
	}

	/**
	 * {@inheritDoc}
	 * <p> Time complexity: O(1)
	 */
	@Override
	public Comparator<T> comparator() {
		return comparator;
	}

	/**
	 * {@inheritDoc}
	 * <p> Time complexity: O(1)
	 */
	@Override
	public boolean isEmpty() {
		return root == null;
	}

	/**
	 * {@inheritDoc}
	 * <p> Time complexity: O(1)
	 */
	@Override
	public int size() {
		return weight(root);
	}

	private static int weight(Node<?> node) {
		return node == null ? 0 : node.weight;
	}

	/**
	 * {@inheritDoc}
	 * <p> Time complexity: O(1)
	 */
	@Override
	public void clear() {
		root = null;
	}

	/**
	 * {@inheritDoc}
	 * <p> Time complexity: O(log n)
	 */
	@Override
	public void insert(T element) {
		Node<T> temp = new Node<>(element);
		root = merge(root, temp);
	}

	/**
	 * Merges two weight-biased leftist heaps.
	 * <p>
	 * The result contains exactly the elements of both arguments and preserves both the heap-order property and the
	 * weight-biased leftist property. Node weights are recomputed as part of the merge.
	 * @param node1 the first heap root
	 * @param node2 the second heap root
	 * @return the root of the merged heap */
	private Node<T> merge(Node<T> node1, Node<T> node2) {
		if (node1 == null) {
			return node2;
		}
		if (node2 == null) {
			return node1;
		}
		if (comparator().compare(node1.element, node2.element) > 0) {
			Node<T> temp = node1;
			node1 = node2;
			node2 = temp;
		}
		node1.right = merge(node1.right, node2);
		if (!verifiesProperty(node1)) {
			Node<T> temp = node1.right;
			node1.right = node1.left;
			node1.left = temp;
		}
		node1.weight = weight(node1.left) + weight(node1.right) + 1;
		return node1;
	}

	/**
	 * {@inheritDoc}
	 * <p> Time complexity: O(1)
	 */
	@Override
	public T minimum() {
		if (isEmpty()) {
			throw new EmptyHeapException("minimum on empty heap");
		}
		return root.element;
	}

	/**
	 * {@inheritDoc}
	 * <p> Time complexity: O(log n)
	 */
	@Override
	public void deleteMinimum() {
		if (isEmpty()) {
			throw new EmptyHeapException("minimum on empty heap");
		}
		root = merge(root.right, root.left);
	}

	@Override
	public String toString() {
		String className = getClass().getSimpleName();
		StringBuilder sb = new StringBuilder(className).append("(");
		toString(sb, root);
		sb.append(")");
		return sb.toString();
	}

	private static void toString(StringBuilder sb, Node<?> node) {
		if (node == null) {
			sb.append("null");
		} else {
			String className = "Node";
			sb.append(className).append("(");
			toString(sb, node.left);
			sb.append(", ");
			sb.append(node.element);
			sb.append(", ");
			toString(sb, node.right);
			sb.append(")");
		}
	}
}
