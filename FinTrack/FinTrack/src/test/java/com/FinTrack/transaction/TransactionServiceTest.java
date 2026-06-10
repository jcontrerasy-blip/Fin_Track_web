package com.FinTrack.transaction;

import com.FinTrack.category.Category;
import com.FinTrack.category.CategoryRepository;
import com.FinTrack.category.CategoryType;
import com.FinTrack.exception.BusinessException;
import com.FinTrack.exception.UnauthorizedException;
import com.FinTrack.transaction.dto.TransactionRequestDTO;
import com.FinTrack.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock private TransactionRepository transactionRepository;
    @Mock private CategoryRepository    categoryRepository;

    @InjectMocks private TransactionService transactionService;

    private User     user;
    private Category category;

    @BeforeEach
    void setUp() {
        user     = User.builder().id(1L).email("test@test.com").fullName("Test").build();
        category = Category.builder().id(6L).name("Alimentacion")
                .type(CategoryType.EXPENSE).icon("🍔").description("Comida").build();
    }

    @Test
    void crear_retornaDTO_cuandoDatosValidos() {
        TransactionRequestDTO dto = buildDto(new BigDecimal("50000"), LocalDate.now(), 6L);

        when(categoryRepository.findById(6L)).thenReturn(Optional.of(category));
        when(transactionRepository.save(any())).thenAnswer(inv -> {
            Transaction t = inv.getArgument(0);
            t.setId(1L);
            return t;
        });

        var result = transactionService.createTransaction(user, dto);

        assertThat(result.getAmount()).isEqualByComparingTo("50000");
        assertThat(result.getDescription()).isEqualTo("Almuerzo");
    }

    @Test
    void crear_lanzaExcepcion_cuandoFechaEsFutura() {
        TransactionRequestDTO dto = buildDto(new BigDecimal("100"),
                LocalDate.now().plusDays(1), 6L);

        assertThatThrownBy(() -> transactionService.createTransaction(user, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("futura");
    }

    @Test
    void crear_lanzaExcepcion_cuandoMontoEsCero() {
        TransactionRequestDTO dto = buildDto(BigDecimal.ZERO, LocalDate.now(), 6L);

        assertThatThrownBy(() -> transactionService.createTransaction(user, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("positivo");
    }

    @Test
    void eliminar_lanzaExcepcion_cuandoNoEsPropietario() {
        User otro = User.builder().id(99L).build();
        Transaction t = Transaction.builder()
                .id(1L).user(user).amount(BigDecimal.TEN)
                .description("T").type(TransactionType.EXPENSE)
                .date(LocalDate.now()).category(category).build();

        when(transactionRepository.findById(1L)).thenReturn(Optional.of(t));

        assertThatThrownBy(() -> transactionService.deleteTransaction(otro, 1L))
                .isInstanceOf(UnauthorizedException.class);
    }

    private TransactionRequestDTO buildDto(BigDecimal amount, LocalDate date, Long catId) {
        TransactionRequestDTO dto = new TransactionRequestDTO();
        dto.setAmount(amount);
        dto.setDescription("Almuerzo");
        dto.setType(TransactionType.EXPENSE);
        dto.setDate(date);
        dto.setCategoryId(catId);
        return dto;
    }
}