package gestorDeVehiculosEmpresariales.services;

import gestorDeVehiculosEmpresariales.dto.novedad.NovedadCreateDTO;
import gestorDeVehiculosEmpresariales.dto.novedad.NovedadResponseDTO;
import gestorDeVehiculosEmpresariales.dto.novedad.NovedadSimpleDTO;
import gestorDeVehiculosEmpresariales.dto.novedad.NovedadUpdateDTO;
import gestorDeVehiculosEmpresariales.entities.*;
import gestorDeVehiculosEmpresariales.exceptions.RecursoNoEncontradoException;
import gestorDeVehiculosEmpresariales.mappers.NovedadMapper;
import gestorDeVehiculosEmpresariales.repositories.EmpleadoRepository;
import gestorDeVehiculosEmpresariales.repositories.NovedadRepository;
import gestorDeVehiculosEmpresariales.repositories.VehiculoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;


@Service
public class NovedadService {
    private static final Logger logger = LoggerFactory.getLogger(NovedadService.class);
    private final NovedadRepository novedadRepository;
    private final VehiculoRepository vehiculoRepository;
    private final EmpleadoRepository empleadoRepository;
    private final VehiculoService vehiculoService;

    public NovedadService(NovedadRepository novedadRepository, EmpleadoRepository empleadoRepository, VehiculoRepository vehiculoRepository, VehiculoService vehiculoService) {
        this.novedadRepository = novedadRepository;
        this.vehiculoRepository = vehiculoRepository;
        this.empleadoRepository = empleadoRepository;
        this.vehiculoService = vehiculoService;
    }

    @Transactional
    public NovedadResponseDTO saveNovedad(NovedadCreateDTO unaNovedad) {
        logger.info("Guardando nueva novedad para el vehículo con id: " + unaNovedad.idVehiculo());

        Vehiculo vehiculo = vehiculoRepository.findById(unaNovedad.idVehiculo()).orElseThrow(() -> {
            logger.warn("No se encontro el vehiculo con el ID: " + unaNovedad.idVehiculo());
            return new RecursoNoEncontradoException("El vehiculo que indica la novedad no se encuentra en el sistema");
        });

        Empleado empleado = empleadoRepository.findById(unaNovedad.idEmpleado()).orElseThrow(() -> {
            logger.warn("No se encontro el empleado con el ID: " + unaNovedad.idEmpleado());
            return new RecursoNoEncontradoException("El empleado que indica la novedad no se encuentra en el sistema");
        });


        Novedad novedad = new Novedad();
        novedad.setDescripcion(unaNovedad.descripcion());
        novedad.setVehiculo(vehiculo);
        novedad.setEmpleado(empleado);
        novedad.setFechaReporte(LocalDateTime.now());
        novedad.setEstadoNovedad(unaNovedad.estadoNovedad());
        novedad.setUrgencia(unaNovedad.urgencia());


        Novedad novedadGuardada = this.novedadRepository.save(novedad);
        this.vehiculoService.recalcularEstadoPorNovedades(vehiculo);
        NovedadResponseDTO novedadDTO = NovedadMapper.toResponseDTO(novedadGuardada);

        logger.info("Guardando novedad con descripción: " + unaNovedad.descripcion() + " para el vehículo con id: " + unaNovedad.idVehiculo() + " reportada por el empleado con id: " + unaNovedad.idEmpleado());
        return novedadDTO;
    }

    @Transactional(readOnly = true)
    public Page<NovedadSimpleDTO> getNovedades(Pageable pageable) {
        logger.info("Obteniendo novedades, página {} de tamaño {}", pageable.getPageNumber(), pageable.getPageSize());

        Page<Novedad> novedades = this.novedadRepository.findAll(pageable);

        Page<NovedadSimpleDTO> novedadesDTO = novedades.map(NovedadMapper::toSimpleDTO);
        logger.info("Se encontraron " + novedadesDTO.getNumberOfElements() + " novedades");

        return novedadesDTO;
    }

    @Transactional(readOnly = true)
    public NovedadResponseDTO getNovedadById(Long idNovedad) {
        logger.info("Obteniendo novedad con id: " + idNovedad);

        Novedad novedad = this.obtenerNovedadPorId(idNovedad);

        logger.info("Novedad encontrada: " + novedad);

        return NovedadMapper.toResponseDTO(novedad);

    }

    @Transactional
    public NovedadResponseDTO updateNovedad(Long idNovedad, NovedadUpdateDTO unaNovedad) {
        logger.info("Actualizando novedad con id: " + idNovedad);
        Novedad novedadExistente = this.obtenerNovedadPorId(idNovedad);


        novedadExistente.setEstadoNovedad(unaNovedad.estadoNovedad());
        novedadExistente.setDescripcion(unaNovedad.descripcion());
        novedadExistente.setUrgencia(unaNovedad.urgencia());

        vehiculoService.recalcularEstadoPorNovedades(novedadExistente.getVehiculo());

        logger.info("Novedad con id: " + idNovedad + " actualizada exitosamente. Nueva descripción: " + unaNovedad.descripcion() + ", Nuevo estado: " + unaNovedad.estadoNovedad());
        return NovedadMapper.toResponseDTO(novedadExistente);
    }

    @Transactional
    public Boolean deleteNovedad(Long idNovedad) {
        logger.info("Eliminando novedad con id: " + idNovedad);
        Novedad novedad = this.obtenerNovedadPorId(idNovedad);


        logger.info("Se eliminó la novedad con id: " + idNovedad + " y descripción: " + novedad.getDescripcion());

        novedadRepository.deleteById(idNovedad);
        vehiculoService.recalcularEstadoPorNovedades(novedad.getVehiculo());

        return Boolean.TRUE;
    }

    private Novedad obtenerNovedadPorId(Long idNovedad) {
        return novedadRepository.findById(idNovedad).orElseThrow(() -> {
            logger.warn("No se encontró la novedad con id: " + idNovedad);
            return new RecursoNoEncontradoException("La novedad con id " + idNovedad + " no existe.");
        });
    }
}
