import edu.princeton.cs.algs4.StdOut;

import java.util.ArrayList;
import java.util.Arrays;

public class Board implements Comparable<Board> {

    private final int n;
    private final int[][] tiles;
    private int hamming = -1;
    private int manhattan = -1;

    public Board(int[][] tiles) {
        if (tiles == null) throw new IllegalArgumentException();
        n = tiles.length;
        this.tiles = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                this.tiles[i][j] = tiles[i][j];
            }
        }
    }

    public String toString() {
        StringBuilder s = new StringBuilder();
        s.append(n + "\n");
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                s.append(String.format("%2d ", tiles[i][j]));
            }
            s.append("\n");
        }
        return s.toString();
    }

    public int dimension() {
        return n;
    }

    public int hamming() {
        if (hamming != -1) return hamming;
        int count = 0;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (tiles[i][j] == 0) continue;
                if (tiles[i][j] != i * n + j + 1) count++;
            }
        }
        hamming = count;
        return count;
    }

    public int manhattan() {
        if (manhattan != -1) return manhattan;
        int sum = 0;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                int value = tiles[i][j];
                if (value == 0) continue;
                int targetRow = (value - 1) / n;
                int targetCol = (value - 1) % n;
                sum += Math.abs(i - targetRow) + Math.abs(j - targetCol);
            }
        }
        manhattan = sum;
        return sum;
    }

    public boolean isGoal() {
        return hamming() == 0;
    }

    public boolean equals(Object y) {
        if (y == this) return true;
        if (y == null || y.getClass() != this.getClass()) return false;
        Board that = (Board) y;
        if (that.n != this.n) return false;
        return Arrays.deepEquals(this.tiles, that.tiles);
    }

    public Iterable<Board> neighbors() {
        ArrayList<Board> neighbors = new ArrayList<>();
        int zeroRow = -1, zeroCol = -1;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (tiles[i][j] == 0) {
                    zeroRow = i;
                    zeroCol = j;
                }
            }
        }
        int[][] directions = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};
        for (int[] d : directions) {
            int newRow = zeroRow + d[0];
            int newCol = zeroCol + d[1];
            if (newRow >= 0 && newRow < n && newCol >= 0 && newCol < n) {
                int[][] copy = copyTiles();
                copy[zeroRow][zeroCol] = copy[newRow][newCol];
                copy[newRow][newCol] = 0;
                neighbors.add(new Board(copy));
            }
        }
        return neighbors;
    }

    public Board twin() {
        int[][] copy = copyTiles();
        int i1 = 0, j1 = 0, i2 = 0, j2 = 1;
        if (tiles[0][0] == 0 || tiles[0][1] == 0) {
            i1 = n - 1; j1 = n - 2; i2 = n - 1; j2 = n - 1;
        }
        int temp = copy[i1][j1];
        copy[i1][j1] = copy[i2][j2];
        copy[i2][j2] = temp;
        return new Board(copy);
    }

    public int compareTo(Board that) {
        return Integer.compare(this.manhattan(), that.manhattan());
    }

    private int[][] copyTiles() {
        int[][] copy = new int[n][n];
        for (int i = 0; i < n; i++) {
            copy[i] = Arrays.copyOf(tiles[i], n);
        }
        return copy;
    }

    public static void main(String[] args) {
        // for testing
    }
}