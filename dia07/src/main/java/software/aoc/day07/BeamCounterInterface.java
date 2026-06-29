package software.aoc.day07;

/** Strategy: contrato de conteo sobre el manifold. El orquestador depende de la abstraccion. */
public interface BeamCounterInterface {
    long count(TachyonManifoldModel manifold);
}
