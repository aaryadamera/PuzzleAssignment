import edu.princeton.cs.algs4.MinPQ;
import edu.princeton.cs.algs4.StdOut;
import edu.princeton.cs.algs4.In;

import java.util.ArrayList;
import java.util.Collections;

public class Solver {

    private final boolean solvable;
    private final ArrayList<Board> solution;

    private class SearchNode implements Comparable<SearchNode> {
        private final Board board;
        private final int moves;
        private final SearchNode previous;
        private final int priority;

        SearchNode(Board board, int moves, SearchNode previous) {
            this.board = board;
            this.moves = moves;
            this.previous = previous;
            this.priority = moves + board.manhattan();
        }

        public int compareTo(SearchNode that) {
            int cmp = Integer.compare(this.priority, that.priority);
            if (cmp == 0) return Integer.compare(this.board.manhattan(), that.board.manhattan());
            return cmp;
        }
    }

    public Solver(Board initial) {
        if (initial == null) throw new IllegalArgumentException();

        MinPQ<SearchNode> pq = new MinPQ<>();
        MinPQ<SearchNode> twinPq = new MinPQ<>();

        pq.insert(new SearchNode(initial, 0, null));
        twinPq.insert(new SearchNode(initial.twin(), 0, null));

        SearchNode current = null;

        while (true) {
            current = process(pq);
            if (current != null) break;
            if (process(twinPq) != null) break;
        }

        solvable = current != null && current.board.isGoal();
        solution = new ArrayList<>();
        if (solvable) {
            while (current != null) {
                solution.add(current.board);
                current = current.previous;
            }
            Collections.reverse(solution);
        }
    }

    private SearchNode process(MinPQ<SearchNode> pq) {
        if (pq.isEmpty()) return null;
        SearchNode node = pq.delMin();
        if (node.board.isGoal()) return node;
        for (Board neighbor : node.board.neighbors()) {
            if (node.previous == null || !neighbor.equals(node.previous.board)) {
                pq.insert(new SearchNode(neighbor, node.moves + 1, node));
            }
        }
        return null;
    }

    public boolean isSolvable() {
        return solvable;
    }

    public int moves() {
        return solvable ? solution.size() - 1 : -1;
    }

    public Iterable<Board> solution() {
        return solvable ? solution : null;
    }

    public static void main(String[] args) {
        In in = new In(args[0]);
        int n = in.readInt();
        int[][] tiles = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                tiles[i][j] = in.readInt();
            }
        }
        Board initial = new Board(tiles);
        Solver solver = new Solver(initial);

        if (!solver.isSolvable()) {
            StdOut.println("No solution possible");
        } else {
            StdOut.println("Minimum number of moves = " + solver.moves());
            for (Board board : solver.solution()) {
                StdOut.println(board);
            }
        }
    }
}