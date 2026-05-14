import java.util.List;


public interface Problem {

    List<Clause> constructClauses();

    default StringBuffer toDIMACS() {
        List<Clause> clauses = constructClauses();
        StringBuffer buffer = new StringBuffer();
        buffer.append("p cnf " + clauses.get(0).propsCount + " " + clauses.size()).append('\n');
        for (Clause c : clauses)
            buffer.append(c.toDIMACS() + " 0").append('\n');
        return buffer;
    }

}
