package com.vinicius.ecommerce.service;

import com.vinicius.ecommerce.dto.request.FuncionarioCargoRequest;
import com.vinicius.ecommerce.dto.request.FuncionarioRequest;
import com.vinicius.ecommerce.dto.response.FuncionarioResponse;
import com.vinicius.ecommerce.entity.Cargo;
import com.vinicius.ecommerce.entity.Funcionario;
import com.vinicius.ecommerce.entity.Role;
import com.vinicius.ecommerce.entity.Usuario;
import com.vinicius.ecommerce.exception.BusinessException;
import com.vinicius.ecommerce.exception.ResourceNotFoundException;
import com.vinicius.ecommerce.repository.CargoRepository;
import com.vinicius.ecommerce.repository.FuncionarioRepository;
import com.vinicius.ecommerce.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FuncionarioService {
    private final FuncionarioRepository funcionarioRepository;
    private final UsuarioRepository usuarioRepository;
    private final CargoRepository cargoRepository;

    @Transactional
    public FuncionarioResponse criar(FuncionarioRequest request) {
        Usuario usuario = usuarioRepository.findById(request.usuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + request.usuarioId()));
        if (!usuario.isAtivo()) throw new BusinessException("Usuário inativo não pode ser funcionário");
        if (usuario.getRole() != Role.GERENTE && usuario.getRole() != Role.ENTREGADOR) {
            throw new BusinessException("Somente GERENTE ou ENTREGADOR podem ser associados a funcionário");
        }
        if (funcionarioRepository.existsByUsuarioId(usuario.getId())) {
            throw new BusinessException("Usuário já possui registro de funcionário");
        }
        Cargo cargo = buscarCargo(request.cargoId());
        validarCargo(usuario, cargo);
        Funcionario funcionario = new Funcionario();
        funcionario.setUsuario(usuario);
        funcionario.setCargo(cargo);
        funcionario.setAtivo(true);
        return FuncionarioResponse.from(funcionarioRepository.save(funcionario));
    }

    public Page<FuncionarioResponse> listar(Pageable pageable) {
        return funcionarioRepository.findAllByOrderByIdAsc(pageable).map(FuncionarioResponse::from);
    }

    public FuncionarioResponse buscar(Long id) { return FuncionarioResponse.from(encontrar(id)); }

    @Transactional
    public FuncionarioResponse alterarCargo(Long id, FuncionarioCargoRequest request) {
        Funcionario funcionario = encontrar(id);
        Cargo cargo = buscarCargo(request.cargoId());
        validarCargo(funcionario.getUsuario(), cargo);
        funcionario.setCargo(cargo);
        return FuncionarioResponse.from(funcionarioRepository.save(funcionario));
    }

    @Transactional
    public FuncionarioResponse alterarAtivo(Long id, boolean ativo) {
        Funcionario funcionario = encontrar(id);
        funcionario.setAtivo(ativo);
        return FuncionarioResponse.from(funcionarioRepository.save(funcionario));
    }

    private Funcionario encontrar(Long id) {
        return funcionarioRepository.findWithUsuarioAndCargoById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Funcionário não encontrado: " + id));
    }

    private Cargo buscarCargo(Long cargoId) {
        return cargoRepository.findById(cargoId)
                .orElseThrow(() -> new ResourceNotFoundException("Cargo não encontrado: " + cargoId));
    }

    private void validarCargo(Usuario usuario, Cargo cargo) {
        if (cargo.getRole() != usuario.getRole()) {
            throw new BusinessException("Cargo incompatível com o perfil do usuário");
        }
    }
}