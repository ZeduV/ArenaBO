package com.arenabo.deporte;

import com.arenabo.exception.ConflictoException;
import com.arenabo.exception.RecursoNoEncontradoException;
import com.arenabo.exception.ReglaNegocioException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeporteService {

    private final DeporteRepository deportes;

    public DeporteService(DeporteRepository deportes) {
        this.deportes = deportes;
    }

    @Transactional(readOnly = true)
    public List<Deporte> listarActivos() {
        return deportes.findByActivoTrueOrderByNombre();
    }

    @Transactional(readOnly = true)
    public Deporte obtener(Long id) {
        return deportes.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Deporte", id));
    }

    /** Exige que el deporte exista y esté activo (se usa al crear o editar canchas). */
    @Transactional(readOnly = true)
    public Deporte obtenerActivo(Long id) {
        Deporte deporte = obtener(id);
        if (!deporte.isActivo()) {
            throw new ReglaNegocioException("El deporte está desactivado");
        }
        return deporte;
    }

    @Transactional(readOnly = true)
    public Map<Long, String> nombresPorId() {
        Map<Long, String> mapa = new HashMap<>();
        for (Deporte d : deportes.findAll()) {
            mapa.put(d.getId(), d.getNombre());
        }
        return mapa;
    }

    @Transactional
    public Deporte crear(String nombre) {
        if (nombre != null && deportes.existsByNombreIgnoreCase(nombre.trim())) {
            throw new ConflictoException("Ya existe un deporte con ese nombre");
        }
        return deportes.save(new Deporte(nombre));
    }

    @Transactional
    public Deporte actualizar(Long id, String nombre, boolean activo) {
        Deporte deporte = obtener(id);
        deporte.renombrar(nombre);
        deporte.cambiarEstado(activo);
        return deporte;
    }
}
