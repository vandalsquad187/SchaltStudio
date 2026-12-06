import de.schaltstudio.core.Circuit;
import de.schaltstudio.core.Engine;
import de.schaltstudio.core.Examples;

/** Prüft die gebauten Beispiele auf Plausibilität. */
public class ExSanity {

    static int fails = 0;

    static void check(String name, boolean cond) {
        if (!cond) { fails++; System.out.println("FAIL: " + name); }
        else System.out.println("ok:   " + name);
    }

    public static void main(String[] args) {
        Examples.Ex motor = null, folge = null;
        for (Examples.Ex ex : Examples.all()) {
            if (ex.circuit.name.contains("Drehstrom")) motor = ex;
            if (ex.circuit.name.contains("Folge")) folge = ex;
        }
        check("Beispiel Motor vorhanden", motor != null);
        check("Beispiel Folgeschaltung vorhanden", folge != null);

        if (motor != null) {
            Circuit c = Examples.all().get(indexOfName(motor.circuit.name)).circuit;
            Engine e = new Engine(c);
            e.running = true;
            Circuit.Comp km = null, s1 = null, m = null;
            for (Circuit.Comp comp : c.comps) {
                if (Circuit.CONTACTOR.equals(comp.tag)) km = comp;
                if (Circuit.PUSHBTN.equals(comp.tag)) s1 = comp;
                if (Circuit.MOTOR.equals(comp.tag)) m = comp;
            }
            check("Motor-Beispiel: Schütz + Taster + Motor drin", km != null && s1 != null && m != null);
            s1.man = true;
            for (int i = 0; i < 6; i++) e.tick();
            check("Motor-Beispiel: Schütz zieht an", km.powered);
            check("Motor-Beispiel: Motor läuft", m.powered);
            s1.man = false;
            for (int i = 0; i < 4; i++) e.tick();
            check("Motor-Beispiel: Selbsthaltung hält", km.powered && m.powered);
        }

        Examples.Ex yd = null;
        for (Examples.Ex ex : Examples.all())
            if (ex.circuit.name.contains("Stern-Dreieck")) yd = ex;
        check("Beispiel Stern-Dreieck vorhanden", yd != null);
        if (yd != null) {
            Circuit c = Examples.all().get(indexOfName(yd.circuit.name)).circuit;
            Engine e = new Engine(c);
            e.running = true;
            Circuit.Comp k1 = null, k2 = null, k3 = null, s1 = null, m = null, f1 = null;
            int kx = 0;
            for (Circuit.Comp comp : c.comps) {
                if (Circuit.CONTACTOR.equals(comp.tag)) {
                    if (kx == 0) k1 = comp; else if (kx == 1) k2 = comp; else k3 = comp;
                    kx++;
                }
                if (Circuit.PUSHBTN.equals(comp.tag)) s1 = comp;
                if (Circuit.MOTOR6.equals(comp.tag)) m = comp;
                if (Circuit.BIMET.equals(comp.tag)) f1 = comp;
            }
            check("Stern-Dreieck-Beispiel: alle Bauteile drin",
                    k1 != null && k2 != null && k3 != null && s1 != null && m != null && f1 != null);
            for (int i = 0; i < 4; i++) e.tick();
            check("Stern-Dreieck-Beispiel: ruht", !k1.powered && !k2.powered && !k3.powered && !m.powered);
            s1.man = true;
            for (int i = 0; i < 10; i++) e.tick();
            check("Stern-Dreieck-Beispiel: K1+K2 an (Stern)", k1.powered && k2.powered && !k3.powered && m.powered);
            for (int i = 0; i < 45; i++) e.tick();
            check("Stern-Dreieck-Beispiel: umgeschaltet (Dreieck)", k1.powered && !k2.powered && k3.powered && m.powered);
            f1.tripped = true;
            for (int i = 0; i < 4; i++) e.tick();
            check("Stern-Dreieck-Beispiel: Motorschutz trennt alles", !k1.powered && !k2.powered && !k3.powered && !m.powered);
        }

        // ---- Wendeschütz ----
        Examples.Ex wd = null;
        for (Examples.Ex ex : Examples.all())
            if (ex.circuit.name.contains("Wendeschütz")) wd = ex;
        check("Beispiel Wendeschütz vorhanden", wd != null);
        if (wd != null) {
            Circuit c = Examples.all().get(indexOfName(wd.circuit.name)).circuit;
            Engine e = new Engine(c);
            e.running = true;
            Circuit.Comp k1 = null, k2 = null, s0 = null, s1 = null, s2 = null, m = null;
            for (Circuit.Comp comp : c.comps) {
                if (Circuit.CONTACTOR.equals(comp.tag)) {
                    if (k1 == null) k1 = comp; else k2 = comp;
                }
                if ("S0".equals(comp.name)) s0 = comp;
                if ("S1".equals(comp.name)) s1 = comp;
                if ("S2".equals(comp.name)) s2 = comp;
                if (Circuit.MOTOR.equals(comp.tag)) m = comp;
            }
            check("Wendeschütz: 2 Schütze, 3 Taster, Motor drin",
                    k1 != null && k2 != null && s0 != null && s1 != null && s2 != null && m != null);
            for (int i = 0; i < 4; i++) e.tick();
            check("Wendeschütz: ruht", !k1.powered && !k2.powered && !m.powered);
            check("Wendeschütz: kein Kurzschluss", !e.shortCircuit);

            s1.man = true;
            for (int i = 0; i < 6; i++) e.tick();
            check("Wendeschütz: vorwärts (K1 zieht, Motor läuft)", k1.powered && m.powered);
            s1.man = false;
            for (int i = 0; i < 4; i++) e.tick();
            check("Wendeschütz: Selbsthaltung hält", k1.powered && m.powered);

            s2.man = true;                       // Rückwärts-Taster gedrückt…
            for (int i = 0; i < 6; i++) e.tick();
            check("Wendeschütz: Gegensprech sperrt K2", !k2.powered && k1.powered);
            s2.man = false;
            for (int i = 0; i < 4; i++) e.tick();
            check("Wendeschütz: immer noch kein Kurzschluss", !e.shortCircuit);

            s0.man = true;                       // Not-Halt betätigen
            for (int i = 0; i < 6; i++) e.tick();
            check("Wendeschütz: Not-Halt trennt alles", !k1.powered && !k2.powered && !m.powered);
            s0.man = false;
            for (int i = 0; i < 4; i++) e.tick();
            check("Wendeschütz: bleibt nach Not-Halt aus", !k1.powered && !m.powered);

            s2.man = true;                       // jetzt rückwärts frei
            for (int i = 0; i < 6; i++) e.tick();
            check("Wendeschütz: rückwärts (K2 zieht, Motor läuft)", k2.powered && m.powered);
            s2.man = false;
            for (int i = 0; i < 4; i++) e.tick();
            check("Wendeschütz: Selbsthaltung K2 hält", k2.powered && m.powered);

            s1.man = true;                       // Gegenrichtung gedrückt: K1 bleibt gesperrt
            for (int i = 0; i < 6; i++) e.tick();
            check("Wendeschütz: Gegensprech sperrt K1", !k1.powered && k2.powered);
            check("Wendeschütz: weiterhin kein Kurzschluss", !e.shortCircuit);
        }

        if (folge != null) {
            Circuit c = Examples.all().get(indexOfName(folge.circuit.name)).circuit;
            Engine e = new Engine(c);
            e.running = true;
            Circuit.Comp zyA = null, zyB = null, vA = null;
            for (Circuit.Comp comp : c.comps) {
                if (Circuit.CYL_S.equals(comp.tag) && zyA == null) zyA = comp;
                else if (Circuit.CYL_S.equals(comp.tag)) zyB = comp;
                if (Circuit.VALVE32.equals(comp.tag)) vA = comp;
            }
            for (int i = 0; i < 10; i++) e.tick();
            check("Folge-Beispiel: Ruhe — B hinten", zyB.cyl < 0.02f);
            vA.man = true;
            for (int i = 0; i < 60; i++) e.tick();
            check("Folge-Beispiel: A voraus", zyA.cyl > 0.95f);
            check("Folge-Beispiel: B folgt", zyB.cyl > 0.3f);
        }

        // ---- Grenzschalter ----
        Examples.Ex gz = null;
        for (Examples.Ex ex : Examples.all())
            if (ex.circuit.name.contains("Grenzschalter")) gz = ex;
        check("Beispiel Grenzschalter vorhanden", gz != null);
        if (gz != null) {
            Circuit c = Examples.all().get(indexOfName(gz.circuit.name)).circuit;
            check("Grenzschalter: keine unverdrahteten Ports", c.openPorts().isEmpty());
            Engine e = new Engine(c);
            e.running = true;
            Circuit.Comp b1 = null, b2 = null, h1 = null, h2 = null, vv = null, zy = null;
            for (Circuit.Comp comp : c.comps) {
                if (Circuit.GRANZ.equals(comp.tag)) b1 = comp;
                if (Circuit.GRANZ_NC.equals(comp.tag)) b2 = comp;
                if (Circuit.LAMP.equals(comp.tag)) {
                    if (h1 == null) h1 = comp; else h2 = comp;
                }
                if (Circuit.VALVE32.equals(comp.tag)) vv = comp;
                if (Circuit.CYL_S.equals(comp.tag)) zy = comp;
            }
            check("Grenzschalter: Bauteile drin und mit dem Zylinder verknüpft",
                    b1 != null && b2 != null && h1 != null && h2 != null && vv != null && zy != null
                            && zy.id.equals(b1.link) && zy.id.equals(b2.link));
            check("Grenzschalter: Namenspräfix B", "B1".equals(b1.name) && "B2".equals(b2.name));
            for (int i = 0; i < 6; i++) e.tick();
            check("Grenzschalter: Grundstellung — H1 aus, H2 an", !h1.powered && h2.powered);
            check("Grenzschalter: kein Kurzschluss", !e.shortCircuit);

            vv.man = true;                       // Zylinder ausfahren
            for (int i = 0; i < 45; i++) e.tick();
            check("Grenzschalter: Zylinder voll ausgefahren", zy.cyl > 0.95f);
            check("Grenzschalter: Position gemeldet — H1 an, H2 aus", h1.powered && !h2.powered);
            check("Grenzschalter: weiterhin kein Kurzschluss", !e.shortCircuit);

            vv.man = false;                      // wieder in die Grundstellung
            for (int i = 0; i < 45; i++) e.tick();
            check("Grenzschalter: Zurück in der Grundstellung", zy.cyl < 0.05f);
            check("Grenzschalter: Meldung zurückgesetzt", !h1.powered && h2.powered);
        }

        // ---- Unverdrahtete Ports ----
        {
            Circuit c = Examples.newEmpty();
            Circuit.Comp s1 = c.addComp(Circuit.PUSHBTN, 6, 10);
            c.addWire(new int[]{1, 10, 6, 10});   // nur der linke Port ist verdrahtet
            check("Offene Ports: ein offener Port", c.openPorts().size() == 1);
            check("Offene Ports: der rechte Port ist offen",
                    c.openPorts().get(0)[0] == s1.x + 3 && c.openPorts().get(0)[1] == s1.y);
            c.addWire(new int[]{9, 10, 30, 10});
            check("Offene Ports: nach dem Ziehen nichts mehr offen", c.openPorts().isEmpty());
        }

        System.out.println(fails == 0 ? "\nALLES OK" : "\n" + fails + " FEHLER");
        if (fails > 0) System.exit(1);
    }

    static int indexOfName(String name) {
        java.util.List<Examples.Ex> all = Examples.all();
        for (int i = 0; i < all.size(); i++)
            if (all.get(i).circuit.name.equals(name)) return i;
        return 0;
    }
}
