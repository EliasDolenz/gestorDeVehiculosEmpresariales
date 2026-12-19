package gestorDeVehiculosEmpresariales.repositories;

import gestorDeVehiculosEmpresariales.entities.Empleado;
import gestorDeVehiculosEmpresariales.entities.Uso;
import gestorDeVehiculosEmpresariales.entities.Vehiculo;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UsoRepository extends JpaRepository<Uso, Long> {
    @Override
    @EntityGraph(attributePaths = {"vehiculo", "empleado"})
    List<Uso> findAll();

    Boolean existsByVehiculoAndFechaFinalizacionIsNull(@NotNull(message = "El vehiculo debe estar especificado") Vehiculo vehiculo);


    boolean existsByEmpleadoAndFechaFinalizacionIsNull(@NotNull(message = "El empleado debe estar especificado") Empleado empleado);
}
