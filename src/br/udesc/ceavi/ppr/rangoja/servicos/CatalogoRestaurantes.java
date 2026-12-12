package br.udesc.ceavi.ppr.rangoja.servicos;

import br.udesc.ceavi.ppr.rangoja.dominio.Restaurante;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class CatalogoRestaurantes {
    private final List<Restaurante> restaurantes = new ArrayList<>();

    public void cadastrar(Restaurante restaurante) {
        Objects.requireNonNull(restaurante, "Restaurante obrigatório");
        boolean jaExiste = restaurantes.stream()
                .anyMatch(r -> r.getId().equalsIgnoreCase(restaurante.getId()));
        if (jaExiste) {
            throw new IllegalArgumentException("Já existe um restaurante cadastrado com o ID: " + restaurante.getId());
        }
        restaurantes.add(restaurante);
    }

    public Optional<Restaurante> buscarPorId(String id) {
        return restaurantes.stream()
                .filter(r -> r.getId().equalsIgnoreCase(id))
                .findFirst();
    }

    public List<Restaurante> listarTodos() {
        return Collections.unmodifiableList(restaurantes);
    }
}