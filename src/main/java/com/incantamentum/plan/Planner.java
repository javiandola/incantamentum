package com.incantamentum.plan;

import com.incantamentum.core.AnvilMath;
import com.incantamentum.core.Leaf;
import com.incantamentum.core.Mode;
import com.incantamentum.core.Optimizer;
import com.incantamentum.data.Books;
import com.incantamentum.data.EnchantInfo;
import com.incantamentum.data.Target;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

/** Convierte una selección en libros que combinar y resuelve el orden fuera del hilo de dibujo. */
public final class Planner {
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "Incantamentum planner");
        thread.setDaemon(true);
        thread.setPriority(Thread.NORM_PRIORITY - 1);
        return thread;
    });
    private static final AtomicLong LATEST = new AtomicLong();

    private Planner() {
    }

    /**
             * Todo aquello de lo que depende un plan.
             *
             * @param wanted   encantamientos que se quieren añadir, en su nivel final
             * @param owned    libros encantados que tiene el jugador
             * @param creative los jugadores con materiales infinitos no tienen límite de «¡Demasiado caro!»
             */
    public record Request(Target target, Map<EnchantInfo, Integer> wanted, List<Books.Owned> owned, Mode mode, boolean creative) {
    }

    /** Un libro que aplica el plan: uno que tiene el jugador o uno nuevo de un solo encantamiento que aún necesita. */
    public record LeafBook(Map<EnchantInfo, Integer> enchantments, Books.Owned owned) {
        public int value() {
            int value = 0;
            for (Map.Entry<EnchantInfo, Integer> entry : enchantments.entrySet()) {
                value += entry.getKey().bookValue(entry.getValue());
            }
            return value;
        }
    }

    /**
             * Resuelve en un hilo de fondo; el futuro devuelto se completa en el hilo del cliente. Una
             * petición que siga en cola cuando llega otra más nueva se salta (su futuro falla con
             * {@link CancellationException}), así que pulsar rápido no acumula búsquedas grandes.
             */
    public static CompletableFuture<PlanView> plan(Request request) {
        List<LeafBook> books = chooseBooks(request.wanted(), request.owned());
        List<Leaf> leaves = new ArrayList<>(books.size());
        for (int i = 0; i < books.size(); i++) {
            LeafBook book = books.get(i);
            leaves.add(new Leaf(i, book.value(), book.owned() == null ? 0 : book.owned().repairCost()));
        }
        int limit = request.creative() ? AnvilMath.NO_LIMIT : AnvilMath.MAX_SURVIVAL_COST;
        long generation = LATEST.incrementAndGet();
        Minecraft minecraft = Minecraft.getInstance();
        return CompletableFuture
            .supplyAsync(() -> {
                if (generation != LATEST.get()) {
                    throw new CancellationException("sustituida por una petición de plan más reciente");
                }
                return Optimizer.solve(request.target().repairCost(), leaves, request.mode(), limit);
            }, WORKER)
            .thenApplyAsync(plan -> PlanView.create(request, books, plan), minecraft::execute);
    }

    /**
             * Usa los libros que tiene el jugador cuando llevan exactamente los encantamientos pedidos y en
             * los niveles pedidos, prefiriendo los que cubren más encantamientos y, luego, los de menos usos
             * previos. Todo lo demás se convierte en un libro nuevo de un solo encantamiento.
             */
    static List<LeafBook> chooseBooks(Map<EnchantInfo, Integer> wanted, List<Books.Owned> owned) {
        List<Books.Owned> usable = new ArrayList<>();
        for (Books.Owned book : owned) {
            boolean exact = book.enchantments().entrySet().stream()
                .allMatch(entry -> Objects.equals(wanted.get(entry.getKey()), entry.getValue()));
            if (exact) {
                usable.add(book);
            }
        }
        usable.sort(Comparator.<Books.Owned>comparingInt(book -> -book.enchantments().size())
            .thenComparingInt(Books.Owned::repairCost)
            .thenComparingInt(Books.Owned::slot));
        Set<EnchantInfo> covered = new HashSet<>();
        List<LeafBook> books = new ArrayList<>();
        for (Books.Owned book : usable) {
            if (Collections.disjoint(book.enchantments().keySet(), covered)) {
                covered.addAll(book.enchantments().keySet());
                books.add(new LeafBook(book.enchantments(), book));
            }
        }
        for (Map.Entry<EnchantInfo, Integer> entry : wanted.entrySet()) {
            if (!covered.contains(entry.getKey())) {
                books.add(new LeafBook(Map.of(entry.getKey(), entry.getValue()), null));
            }
        }
        return books;
    }
}
