package com.ufps.tareas.service;

import com.ufps.tareas.entity.Tarea;
import com.ufps.tareas.repository.TareaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TareaService {

    private final TareaRepository repo;

    public TareaService(TareaRepository repo) {
        this.repo = repo;
    }

    public List<Tarea> listarTodas() {
        return repo.findAll();
    }

    public Tarea crear(Tarea tarea) {
        return repo.save(tarea);
    }

    public Tarea obtener(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Tarea no encontrada: " + id));
    }

    public Tarea completar(Long id) {
        Tarea t = obtener(id);
        t.setCompletada(true);
        return repo.save(t);
    }
}
