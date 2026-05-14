import java.util.ArrayList;
import java.util.List;

public class Elettortenetek implements Problem {

    private final int TOTAL_VARS = 75;

    // Konstansok oszlpok/sorok
    private final int HETFO = 0, KEDD = 1, SZERDA = 2, CSUTORTOK = 3, PENTEK = 4;
    private final int BEA = 0, REZSO = 1, IMRE = 2, EDE = 3, KATA = 4;
    private final int CSENGO = 0, DOBOS = 1, MARVANY = 2, TUL = 3, ZENE = 4;
    private final int P1500 = 0, P1700 = 1, P2000 = 2, P2200 = 3, P2350 = 4;

    // Segédfüggvények, amik visszaadják a SAT változó azonosítóját (1-től 75-ig)
    private int varE(int nap, int szerkeszto) { return (nap * 5 + szerkeszto) + 1; }
    private int varB(int nap, int konyv) { return 25 + (nap * 5 + konyv) + 1; }
    private int varP(int nap, int ar) { return 50 + (nap * 5 + ar) + 1; }

    @Override
    public List<Clause> constructClauses() {
        List<Clause> clauses = new ArrayList<>();

        // --- ALAPSZABÁLYOK: Bijektív leképezés (Exactly One) ---
        for (int i = 0; i < 5; i++) {
            // Minden naphoz pontosan egy szerkesztő, könyv, ár
            addExactlyOne(clauses, varE(i, 0), varE(i, 1), varE(i, 2), varE(i, 3), varE(i, 4));
            addExactlyOne(clauses, varB(i, 0), varB(i, 1), varB(i, 2), varB(i, 3), varB(i, 4));
            addExactlyOne(clauses, varP(i, 0), varP(i, 1), varP(i, 2), varP(i, 3), varP(i, 4));

            // Minden szerkesztő, könyv, ár pontosan egy napon szerepel
            addExactlyOne(clauses, varE(0, i), varE(1, i), varE(2, i), varE(3, i), varE(4, i));
            addExactlyOne(clauses, varB(0, i), varB(1, i), varB(2, i), varB(3, i), varB(4, i));
            addExactlyOne(clauses, varP(0, i), varP(1, i), varP(2, i), varP(3, i), varP(4, i));
        }

        // --- NYOMOK (CLUES) FELDOLGOZÁSA ---

        // 1. Sem a hétfőn boltokba került könyvet, sem a Csengőt nem női szerkesztő (Bea, Kata) dolgozta át.
        // a hétfői könyv nem a Csengő.
        addClause(clauses, -varB(HETFO, CSENGO));
        addClause(clauses, -varE(HETFO, BEA));
        addClause(clauses, -varE(HETFO, KATA));
        for (int d = 0; d < 5; d++) {
            addClause(clauses, -varB(d, CSENGO), -varE(d, BEA));
            addClause(clauses, -varB(d, CSENGO), -varE(d, KATA));
        }

        // 2. A hétfői mű és a Csengő is kevesebbe kerül, mint Abafi Bea könyve...
        for (int p_hetfo = 0; p_hetfo < 5; p_hetfo++) {
            for (int p_bea = 0; p_bea <= p_hetfo; p_bea++) { // Ha Bea ára <= Hétfő ára, az ellentmondás
                for (int d_bea = 0; d_bea < 5; d_bea++) {
                    addClause(clauses, -varP(HETFO, p_hetfo), -varE(d_bea, BEA), -varP(d_bea, p_bea));
                }
            }
        }
        for (int d_cse = 0; d_cse < 5; d_cse++) {
            for (int p_cse = 0; p_cse < 5; p_cse++) {
                for (int d_bea = 0; d_bea < 5; d_bea++) {
                    for (int p_bea = 0; p_bea <= p_cse; p_bea++) { // Ha Bea ára <= Csengő ára, az ellentmondás
                        addClause(clauses, -varB(d_cse, CSENGO), -varP(d_cse, p_cse), -varE(d_bea, BEA), -varP(d_bea, p_bea));
                    }
                }
            }
        }
        // Bea egy nappal Joszkin Ede könyve előtt jelent meg.
        addClause(clauses, -varE(PENTEK, BEA)); // Bea nem lehet pénteken
        addClause(clauses, -varE(HETFO, EDE));  // Ede nem lehet hétfőn
        for (int d = 0; d < 4; d++) {
            addClause(clauses, -varE(d, BEA), varE(d + 1, EDE));
            addClause(clauses, -varE(d + 1, EDE), varE(d, BEA));
        }

        // 3. A Túl mindenen drágább, mint Dalos Rezső szerkesztése.
        for (int d_tul = 0; d_tul < 5; d_tul++) {
            for (int p_tul = 0; p_tul < 5; p_tul++) {
                for (int d_rez = 0; d_rez < 5; d_rez++) {
                    for (int p_rez = p_tul; p_rez < 5; p_rez++) { // Ha Rezső ára >= Túl mindenen ára, ellentmondás
                        addClause(clauses, -varB(d_tul, TUL), -varP(d_tul, p_tul), -varE(d_rez, REZSO), -varP(d_rez, p_rez));
                    }
                }
            }
        }

        // 4. A Márványfejek-et csütörtök óta lehet kapni.
        addClause(clauses, varB(CSUTORTOK, MARVANY));

        // 5. Az 1700 forintos önéletrajzot Pálos Kata öntötte végső formába...
        for (int d = 0; d < 5; d++) {
            addClause(clauses, -varP(d, P1700), varE(d, KATA));
            addClause(clauses, -varE(d, KATA), varP(d, P1700));
        }
        // ...ez a mű már a Márványfejek (csütörtök) előtt a boltokban volt.
        addClause(clauses, -varE(CSUTORTOK, KATA));
        addClause(clauses, -varE(PENTEK, KATA));

        // 6. A szerdai megjelenésű könyv volt a legolcsóbb (1500 Ft).
        addClause(clauses, varP(SZERDA, P1500));

        // 7. A Dobos Torta ára 2350 forint.
        for (int d = 0; d < 5; d++) {
            addClause(clauses, -varB(d, DOBOS), varP(d, P2350));
            addClause(clauses, -varP(d, P2350), varB(d, DOBOS));
        }

        // 8. Gémes Imre a rock-sztár kéziratát (Zene-bona) szerkesztette át.
        for (int d = 0; d < 5; d++) {
            addClause(clauses, -varE(d, IMRE), varB(d, ZENE));
            addClause(clauses, -varB(d, ZENE), varE(d, IMRE));
        }

        return clauses;
    }


    // Hozzáad egy egyszerű klózt a listához
    private void addClause(List<Clause> clauses, int... literals) {
        Clause c = new Clause(TOTAL_VARS);
        for (int l : literals) {
            int p = Math.abs(l) - 1; // A te Clause osztályod 0-tól indexeli a biteket
            c.set(p, l > 0);
        }
        clauses.add(c);
    }

    // Biztosítja, hogy a megadott változók közül pontosan egy legyen IGAZ
    private void addExactlyOne(List<Clause> clauses, int... vars) {
        // Legalább egy igaz
        addClause(clauses, vars);
        // Legfeljebb egy igaz (bármely két változó nem lehet egyszerre igaz)
        for (int i = 0; i < vars.length; i++) {
            for (int j = i + 1; j < vars.length; j++) {
                addClause(clauses, -vars[i], -vars[j]);
            }
        }
    }

    public static void main(String[] args) {
        System.out.println(new Elettortenetek().toDIMACS());
    }
}