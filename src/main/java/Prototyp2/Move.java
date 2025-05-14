package Prototyp2;

import java.util.List;
import java.util.Scanner;

public class Move {
    public final int from;        // Index 0–48 der Start-Position
    public final int to;          // Index 0–48 der Ziel-Position
    public final int moved;       // Anzahl der „gestapelten“ Türme, die gezogen wurden
    public final boolean is_Guard;

    public Move(boolean is_Guard, int from, int to, int moved) {
        this.from     = from;
        this.to       = to;
        this.moved    = moved;
        this.is_Guard = is_Guard;
    }

    public int getFrom() {
        return from;
    }

    public int getTo() {
        return to;
    }
    public int getMoved() {
        return moved;
    }

    @Override
    public String toString() {
        if (is_Guard) {
            return idxToSquare(from) + "-" + idxToSquare(to)+ "-" +1;
        }else return idxToSquare(from) + "-" + idxToSquare(to) + "-" + moved;
    }



    private static String idxToSquare(int idx) {
        char file = (char)('A' + (idx % 7));
        char rank = (char)('1' + (idx / 7));
        return "" + file + rank;
    }

}

