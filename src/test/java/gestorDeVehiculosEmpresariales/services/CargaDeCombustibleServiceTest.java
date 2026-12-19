package gestorDeVehiculosEmpresariales.services;

import gestorDeVehiculosEmpresariales.dto.cargaDeCombustible.CargaDeCombustibleCreateDTO;
import gestorDeVehiculosEmpresariales.dto.cargaDeCombustible.CargaDeCombustibleUpdateDTO;
import gestorDeVehiculosEmpresariales.entities.CargaDeCombustible;
import gestorDeVehiculosEmpresariales.entities.Combustible;
import gestorDeVehiculosEmpresariales.entities.Empleado;
import gestorDeVehiculosEmpresariales.entities.Vehiculo;
import gestorDeVehiculosEmpresariales.repositories.CargaDeCombustibleRepository;
import gestorDeVehiculosEmpresariales.repositories.EmpleadoRepository;
import gestorDeVehiculosEmpresariales.repositories.VehiculoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CargaDeCombustibleServiceTest {
    @Mock
    EmpleadoRepository empleadoRepository;

    @Mock
    CargaDeCombustibleRepository cargaDeCombustibleRepository;

    @Mock
    VehiculoRepository vehiculoRepository;

    @InjectMocks
    CargaDeCombustibleService cargaDeCombustibleService;

    private Vehiculo vehiculo() {
        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setId(1L);
        vehiculo.setKmActual(10000);
        return vehiculo;
    }

    private Empleado empleado() {
        Empleado empleado = new Empleado();
        empleado.setId(1L);
        return empleado;
    }

    private CargaDeCombustible cargaDeCombustible() {
        CargaDeCombustible carga = new CargaDeCombustible();
        carga.setId(1L);
        carga.setVehiculo(vehiculo());
        carga.setEmpleado(empleado());
        carga.setKmVehiculo(9500);
        return carga;
    }

    @Test
    @DisplayName("corrección con mas km que el vehiculo actual")
    void cargaCombustibleActualizaKmVehiculo() {
        CargaDeCombustible carga = cargaDeCombustible();
        CargaDeCombustibleUpdateDTO dto = new CargaDeCombustibleUpdateDTO(40.0, 10500, LocalDateTime.now());


        when(cargaDeCombustibleRepository.findById(1L)).thenReturn(Optional.of(carga));

        cargaDeCombustibleService.updateCarga(1L, dto);

        assertEquals(10500, carga.getKmVehiculo());
        assertEquals(10500, carga.getVehiculo().getKmActual());
    }

    @Test
    @DisplayName("Una carga con más km actualiza el vehiculo y llena el tanque")
    void cargaConMasKmActualizaVehiculoYLlenaTanque() {
        Vehiculo vehiculo = vehiculo();
        vehiculo.setNivelCombustible(Combustible.MEDIO);
        CargaDeCombustibleCreateDTO dto = new CargaDeCombustibleCreateDTO(1L, 40.0, 10500, 1L, LocalDateTime.now());


        when(vehiculoRepository.findById(1L)).thenReturn(Optional.of(vehiculo));
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado()));
        when(cargaDeCombustibleRepository.save(any())).thenAnswer(inv -> inv.getArguments()[0]);

        cargaDeCombustibleService.saveCarga(dto);

        assertEquals(10500, vehiculo.getKmActual());
        assertEquals(Combustible.LLENO, vehiculo.getNivelCombustible());
    }

    @Test
    @DisplayName("Una carga con menos km no actualiza el km ni llena el vehiculo")
    void cargaConMenosKmNoActualizaKmNiLlenaVehiculo() {
        Vehiculo vehiculo = vehiculo();
        vehiculo.setNivelCombustible(Combustible.MEDIO);
        CargaDeCombustibleCreateDTO dto = new CargaDeCombustibleCreateDTO(1L, 40.0, 9500, 1L, LocalDateTime.now());


        when(vehiculoRepository.findById(1L)).thenReturn(Optional.of(vehiculo));
        when(empleadoRepository.findById(1L)).thenReturn(Optional.of(empleado()));
        when(cargaDeCombustibleRepository.save(any())).thenAnswer(inv -> inv.getArguments()[0]);

        cargaDeCombustibleService.saveCarga(dto);

        assertEquals(10000, vehiculo.getKmActual());
        assertEquals(Combustible.MEDIO, vehiculo.getNivelCombustible());
        verify(cargaDeCombustibleRepository).save(any());
    }

}
