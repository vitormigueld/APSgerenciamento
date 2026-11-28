package sgos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sgos.model.Cliente;
import java.util.List;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    // Pesquisa por nome (ignorando maiúsculas/minúsculas)
    List<Cliente> findByNomeContainingIgnoreCase(String nome);

    // Pesquisa por CPF/CNPJ
    List<Cliente> findByCpfCnpjContaining(String cpfCnpj);
    }
