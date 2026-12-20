package gestorDeVehiculosEmpresariales.repositories;

import gestorDeVehiculosEmpresariales.entities.CargaDeCombustible;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CargaDeCombustibleRepository extends JpaRepository<CargaDeCombustible, Long> {

    @Override
    @EntityGraph(attributePaths = {"vehiculo"})
    Page<CargaDeCombustible> findAll(Pageable pageable);

    List<CargaDeCombustible> findByVehiculoId(Long idVehiculo);


    List<CargaDeCombustible> findByVehiculoIdOrderByFechaRecargaDesc(Long idVehiculo);
}
