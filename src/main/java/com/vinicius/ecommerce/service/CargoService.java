package com.vinicius.ecommerce.service;

import com.vinicius.ecommerce.dto.request.CargoRequest;
import com.vinicius.ecommerce.dto.request.CargoUpdateRequest;
import com.vinicius.ecommerce.dto.response.CargoResponse;
import com.vinicius.ecommerce.entity.Cargo;
import com.vinicius.ecommerce.exception.BusinessException;
import com.vinicius.ecommerce.exception.ResourceNotFoundException;
import com.vinicius.ecommerce.repository.CargoRepository;
import com.vinicius.ecommerce.repository.FuncionarioRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CargoService {
    private final CargoRepository cargoRepository;
    private final FuncionarioRepository funcionarioRepository;

    @Transactional
    public CargoResponse criar(CargoRequest request) {
        validarSalario(request.salarioBase());
        String nome = normalizarNome(request.nome());
        if (cargoRepository.existsByNomeIgnoreCase(nome)) {
            throw new BusinessException("Já existe cargo com esse nome");
        }
        Cargo cargo = new Cargo();
        cargo.setNome(nome);
        cargo.setSalarioBase(request.salarioBase());
        return CargoResponse.from(cargoRepository.save(cargo));
    }

    public Page<CargoResponse> listar(Pageable pageable) {
        return cargoRepository.findAllByOrderByNomeAsc(pageable).map(CargoResponse::from);
    }

    public CargoResponse buscar(Long id) { return CargoResponse.from(encontrar(id)); }

    @Transactional
    public CargoResponse atualizar(Long id, CargoUpdateRequest request) {
        Cargo cargo = encontrar(id);
        if (request.nome() != null) {
            String nome = normalizarNome(request.nome());
            if (cargoRepository.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
                throw new BusinessException("Já existe cargo com esse nome");
            }
            cargo.setNome(nome);
        }
        if (request.salarioBase() != null) {
            validarSalario(request.salarioBase());
            cargo.setSalarioBase(request.salarioBase());
        }
        return CargoResponse.from(cargoRepository.save(cargo));
    }

    @Transactional
    public void excluir(Long id) {
        Cargo cargo = encontrar(id);
        if (funcionarioRepository.existsByCargoId(id)) {
            throw new BusinessException("Cargo está vinculado a funcionários");
        }
        cargoRepository.delete(cargo);
    }

    private Cargo encontrar(Long id) {
        return cargoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cargo não encontrado: " + id));
    }

    private String normalizarNome(String nome) { return nome.trim().replaceAll("\\s+", " "); }

    private void validarSalario(BigDecimal salario) {
        if (salario == null || salario.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Salário base não pode ser negativo");
        }
    }
}
