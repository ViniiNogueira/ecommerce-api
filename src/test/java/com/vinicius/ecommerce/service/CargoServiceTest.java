package com.vinicius.ecommerce.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.vinicius.ecommerce.dto.request.CargoRequest;
import com.vinicius.ecommerce.dto.request.CargoUpdateRequest;
import com.vinicius.ecommerce.entity.Cargo;
import com.vinicius.ecommerce.exception.BusinessException;
import com.vinicius.ecommerce.exception.ResourceNotFoundException;
import com.vinicius.ecommerce.repository.CargoRepository;
import com.vinicius.ecommerce.repository.FuncionarioRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CargoServiceTest {
    @Mock private CargoRepository cargoRepository;
    @Mock private FuncionarioRepository funcionarioRepository;
    @InjectMocks private CargoService cargoService;

    @Test
    void criaCargoNormalizandoNome() {
        when(cargoRepository.existsByNomeIgnoreCase("Gerente de Loja")).thenReturn(false);
        when(cargoRepository.save(any(Cargo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = cargoService.criar(new CargoRequest("  Gerente   de Loja ", new BigDecimal("5000.00")));

        assertEquals("Gerente de Loja", response.nome());
        assertEquals(new BigDecimal("5000.00"), response.salarioBase());
    }

    @Test
    void rejeitaNomeDuplicado() {
        when(cargoRepository.existsByNomeIgnoreCase("Gerente")).thenReturn(true);
        assertThrows(BusinessException.class,
                () -> cargoService.criar(new CargoRequest("Gerente", new BigDecimal("5000.00"))));
        verify(cargoRepository, never()).save(any());
    }

    @Test
    void rejeitaSalarioNegativo() {
        assertThrows(BusinessException.class,
                () -> cargoService.criar(new CargoRequest("Cargo", new BigDecimal("-1.00"))));
    }

    @Test
    void patchAtualizaSomenteSalario() {
        Cargo cargo = cargo();
        when(cargoRepository.findById(1L)).thenReturn(Optional.of(cargo));
        when(cargoRepository.save(cargo)).thenReturn(cargo);

        var response = cargoService.atualizar(1L, new CargoUpdateRequest(null, new BigDecimal("6500.00")));

        assertEquals("Analista", response.nome());
        assertEquals(new BigDecimal("6500.00"), response.salarioBase());
    }

    @Test
    void bloqueiaExclusaoComFuncionarioVinculado() {
        when(cargoRepository.findById(1L)).thenReturn(Optional.of(cargo()));
        when(funcionarioRepository.existsByCargoId(1L)).thenReturn(true);
        assertThrows(BusinessException.class, () -> cargoService.excluir(1L));
        verify(cargoRepository, never()).delete(any(Cargo.class));
    }

    @Test
    void buscaIdInexistenteRetorna404() {
        when(cargoRepository.findById(9L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> cargoService.buscar(9L));
    }

    private Cargo cargo() {
        Cargo cargo = new Cargo();
        cargo.setId(1L);
        cargo.setNome("Analista");
        cargo.setSalarioBase(new BigDecimal("5000.00"));
        return cargo;
    }
}
