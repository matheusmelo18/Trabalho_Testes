package br.pucrs.vvs;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


@DisplayName("ContaBancaria")
class ContaBancariaTest {


    @Nested
    @DisplayName("Construtor")
    class ConstrutorTest {

        @Test
        @DisplayName("deve criar conta com saldo zero e ativa por padrão")
        void deveCriarContaComValoresPadrao() {
            ContaBancaria conta = new ContaBancaria("001", "Alice", 0);

            assertEquals("001", conta.getNumero());
            assertEquals("Alice", conta.getTitular());
            assertEquals(0.0, conta.getSaldo());
            assertTrue(conta.isAtiva());
            assertFalse(conta.isVip());
        }

        @Test
        @DisplayName("deve lançar exceção quando número for nulo")
        void deveLancarExcecaoQuandoNumeroForNulo() {
            assertThrows(IllegalArgumentException.class,
                    () -> new ContaBancaria(null, "Alice", 0));
        }

        @Test
        @DisplayName("deve lançar exceção quando número for em branco")
        void deveLancarExcecaoQuandoNumeroForEmBranco() {
            assertThrows(IllegalArgumentException.class,
                    () -> new ContaBancaria("   ", "Alice", 0));
        }

        @Test
        @DisplayName("deve lançar exceção quando titular for nulo")
        void deveLancarExcecaoQuandoTitularForNulo() {
            assertThrows(IllegalArgumentException.class,
                    () -> new ContaBancaria("001", null, 0));
        }

        @Test
        @DisplayName("deve lançar exceção quando dias de existência for negativo")
        void deveLancarExcecaoQuandoDiasForNegativo() {
            assertThrows(IllegalArgumentException.class,
                    () -> new ContaBancaria("001", "Alice", -1));
        }
    }


    @Nested
    @DisplayName("Depósito")
    class DepositoTest {

        private ContaBancaria conta;

        @BeforeEach
        void setUp() {
            conta = new ContaBancaria("001", "Alice", 10);
        }

        @Test
        @DisplayName("deve aumentar o saldo pelo valor depositado")
        void deveAumentarSaldo() {
            conta.depositar(500.00);
            assertEquals(500.00, conta.getSaldo(), 0.001);
        }

        @Test
        @DisplayName("deve acumular múltiplos depósitos corretamente")
        void deveAcumularDepositos() {
            conta.depositar(200.00);
            conta.depositar(300.00);
            assertEquals(500.00, conta.getSaldo(), 0.001);
        }

        @Test
        @DisplayName("deve lançar exceção para valor zero")
        void deveLancarExcecaoParaValorZero() {
            assertThrows(IllegalArgumentException.class,
                    () -> conta.depositar(0));
        }

        @Test
        @DisplayName("deve lançar exceção para valor negativo")
        void deveLancarExcecaoParaValorNegativo() {
            assertThrows(IllegalArgumentException.class,
                    () -> conta.depositar(-100));
        }

        @Test
        @DisplayName("deve lançar exceção quando conta estiver inativa")
        void deveLancarExcecaoQuandoContaInativa() {
            conta.encerrar();
            assertThrows(IllegalStateException.class,
                    () -> conta.depositar(100));
        }
    }


    @Nested
    @DisplayName("Saque")
    class SaqueTest {

        private ContaBancaria conta;

        @BeforeEach
        void setUp() {
            conta = new ContaBancaria("002", "Bob", 60);
            conta.depositar(2_000.00);
        }

        @Test
        @DisplayName("deve reduzir o saldo pelo valor sacado")
        void deveReduzirSaldo() {
            conta.sacar(500.00);
            assertEquals(1_500.00, conta.getSaldo(), 0.001);
        }

        @Test
        @DisplayName("deve permitir saque de exatamente R$ 1.000,00")
        void devePermitirSaqueExatamenteNoLimite() {
            // Valor exatamente no limite → sem restrição de tempo
            assertDoesNotThrow(() -> conta.sacar(1_000.00));
            assertEquals(1_000.00, conta.getSaldo(), 0.001);
        }

        @Test
        @DisplayName("deve permitir saque de exatamente R$ 1.000,00 com conta nova")
        void devePermitirSaqueExatamenteNoLimiteComContaNova() {
            ContaBancaria contaNova = new ContaBancaria("004", "Carla", 10);
            contaNova.depositar(2_000.00);

            assertDoesNotThrow(() -> contaNova.sacar(1_000.00));
            assertEquals(1_000.00, contaNova.getSaldo(), 0.001);
        }

        @Test
        @DisplayName("deve permitir saque acima de R$ 1.000,00 com conta >= 30 dias")
        void devePermitirSaqueAltoComContaAntiga() {
            // conta tem 60 dias → acima do limite de 30
            assertDoesNotThrow(() -> conta.sacar(1_500.00));
            assertEquals(500.00, conta.getSaldo(), 0.001);
        }

        @Test
        @DisplayName("deve permitir saque acima de R$ 1.000,00 com exatamente 30 dias")
        void devePermitirSaqueAltoComExatamente30Dias() {
            ContaBancaria contaTrintena = new ContaBancaria("004", "Carla", 30);
            contaTrintena.depositar(2_000.00);

            assertDoesNotThrow(() -> contaTrintena.sacar(1_001.00));
            assertEquals(999.00, contaTrintena.getSaldo(), 0.001);
        }

        @Test
        @DisplayName("deve bloquear saque acima de R$ 1.000,00 com conta < 30 dias")
        void deveBloquearSaqueAltoComContaNova() {
            ContaBancaria contaNova = new ContaBancaria("003", "Carol", 10);
            contaNova.depositar(2_000.00);

            assertThrows(IllegalArgumentException.class,
                    () -> contaNova.sacar(1_001.00));
        }

        @Test
        @DisplayName("deve bloquear saque acima de R$ 1.000,00 com exatamente 29 dias")
        void deveBloquearSaqueAltoComVintENoveDias() {
            ContaBancaria contaNova = new ContaBancaria("003", "Carol", 29);
            contaNova.depositar(2_000.00);

            assertThrows(IllegalArgumentException.class,
                    () -> contaNova.sacar(1_001.00));
        }

        @Test
        @DisplayName("deve lançar exceção para saldo insuficiente")
        void deveLancarExcecaoParaSaldoInsuficiente() {
            assertThrows(IllegalArgumentException.class,
                    () -> conta.sacar(3_000.00));
        }

        @Test
        @DisplayName("deve lançar exceção para valor zero")
        void deveLancarExcecaoParaValorZero() {
            assertThrows(IllegalArgumentException.class,
                    () -> conta.sacar(0));
        }

        @Test
        @DisplayName("deve lançar exceção para valor negativo")
        void deveLancarExcecaoParaValorNegativo() {
            assertThrows(IllegalArgumentException.class,
                    () -> conta.sacar(-50));
        }

        @Test
        @DisplayName("deve lançar exceção quando conta estiver inativa")
        void deveLancarExcecaoQuandoContaInativa() {
            conta.encerrar();
            assertThrows(IllegalStateException.class,
                    () -> conta.sacar(100));
        }
    }


    @Nested
    @DisplayName("Transferência")
    class TransferenciaTest {

        private ContaBancaria origem;
        private ContaBancaria destino;

        @BeforeEach
        void setUp() {
            origem  = new ContaBancaria("010", "Diana", 60);
            destino = new ContaBancaria("011", "Eduardo", 60);
            origem.depositar(1_000.00);
        }

        @Test
        @DisplayName("deve mover saldo da origem para o destino")
        void deveMoverSaldo() {
            origem.transferir(destino, 400.00);

            assertEquals(600.00, origem.getSaldo(), 0.001);
            assertEquals(400.00, destino.getSaldo(), 0.001);
        }

        @Test
        @DisplayName("deve lançar exceção quando destino for nulo")
        void deveLancarExcecaoQuandoDestinoForNulo() {
            assertThrows(IllegalArgumentException.class,
                    () -> origem.transferir(null, 100));
        }

        @Test
        @DisplayName("deve lançar exceção quando conta de destino estiver inativa")
        void deveLancarExcecaoQuandoDestinoInativo() {
            destino.encerrar();
            assertThrows(IllegalArgumentException.class,
                    () -> origem.transferir(destino, 100));
        }

        @Test
        @DisplayName("deve lançar exceção para saldo insuficiente na origem")
        void deveLancarExcecaoParaSaldoInsuficiente() {
            assertThrows(IllegalArgumentException.class,
                    () -> origem.transferir(destino, 5_000.00));
        }

        @Test
        @DisplayName("deve lançar exceção quando origem estiver inativa")
        void deveLancarExcecaoQuandoOrigemInativa() {
            origem.encerrar();

            assertThrows(IllegalStateException.class,
                    () -> origem.transferir(destino, 100));
        }
    }


    @Nested
    @DisplayName("Rendimento")
    class RendimentoTest {

        @Test
        @DisplayName("deve aplicar 0,5% para conta comum")
        void deveAplicarTaxaPadrao() {
            ContaBancaria conta = new ContaBancaria("020", "Flávia", 0);
            conta.depositar(1_000.00);

            conta.aplicarRendimento();

            // 1000 + 0,5% = 1005,00
            assertEquals(1_005.00, conta.getSaldo(), 0.001);
        }

        @Test
        @DisplayName("deve aplicar 1,0% para conta VIP")
        void deveAplicarTaxaVip() {
            ContaBancaria conta = new ContaBancaria("021", "Gabriel", 0);
            conta.setVip(true);
            conta.depositar(1_000.00);

            conta.aplicarRendimento();

            // 1000 + 1,0% = 1010,00
            assertEquals(1_010.00, conta.getSaldo(), 0.001);
        }

        @Test
        @DisplayName("deve lançar exceção quando conta estiver inativa")
        void deveLancarExcecaoQuandoContaInativa() {
            ContaBancaria conta = new ContaBancaria("022", "Helena", 0);
            conta.depositar(500.00);
            conta.encerrar();

            assertThrows(IllegalStateException.class, conta::aplicarRendimento);
        }

        @Test
        @DisplayName("rendimento sobre saldo zero deve manter saldo zero")
        void rendimentoSobreSaldoZeroDeveManterZero() {
            ContaBancaria conta = new ContaBancaria("023", "Igor", 0);
            conta.aplicarRendimento();
            assertEquals(0.0, conta.getSaldo(), 0.001);
        }
    }

    @Nested
    @DisplayName("Atualização de estado")
    class AtualizacaoDeEstadoTest {

        @Test
        @DisplayName("deve atualizar o status VIP da conta")
        void deveAtualizarVip() {
            ContaBancaria conta = new ContaBancaria("024", "Laura", 0);

            assertFalse(conta.isVip());

            conta.setVip(true);

            assertTrue(conta.isVip());
        }

        @Test
        @DisplayName("deve atualizar os dias de existência")
        void deveAtualizarDiasDeExistencia() {
            ContaBancaria conta = new ContaBancaria("025", "Marcos", 0);

            conta.setDiasDeExistencia(31);

            assertEquals(31, conta.getDiasDeExistencia());
        }

        @Test
        @DisplayName("deve lançar exceção ao definir dias de existência negativos")
        void deveLancarExcecaoAoDefinirDiasNegativos() {
            ContaBancaria conta = new ContaBancaria("026", "Nina", 0);

            assertThrows(IllegalArgumentException.class,
                    () -> conta.setDiasDeExistencia(-1));
        }
    }

    @Nested
    @DisplayName("Encerramento")
    class EncerramentoTest {

        @Test
        @DisplayName("deve tornar a conta inativa")
        void deveTornarContaInativa() {
            ContaBancaria conta = new ContaBancaria("030", "Julia", 0);
            conta.encerrar();
            assertFalse(conta.isAtiva());
        }

        @Test
        @DisplayName("deve lançar exceção ao encerrar conta já inativa")
        void deveLancarExcecaoAoEncerrarContaJaInativa() {
            ContaBancaria conta = new ContaBancaria("031", "Kevin", 0);
            conta.encerrar();
            assertThrows(IllegalStateException.class, conta::encerrar);
        }
    }
}
