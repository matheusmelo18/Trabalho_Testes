package br.pucrs.vvs;

public class ContaBancaria {


    public static final double LIMITE_SAQUE_SEM_RESTRICAO = 1_000.00;


    public static final int DIAS_MINIMOS_PARA_SAQUE_ALTO = 30;


    public static final double TAXA_RENDIMENTO_PADRAO = 0.005;

    public static final double TAXA_RENDIMENTO_VIP = 0.010;


    private final String numero;
    private final String titular;
    private double saldo;
    private boolean ativa;
    private boolean vip;
    private int diasDeExistencia;



    public ContaBancaria(String numero, String titular, int diasDeExistencia) {
        if (numero == null || numero.isBlank()) {
            throw new IllegalArgumentException("Número da conta não pode ser vazio.");
        }
        if (titular == null || titular.isBlank()) {
            throw new IllegalArgumentException("Titular não pode ser vazio.");
        }
        if (diasDeExistencia < 0) {
            throw new IllegalArgumentException("Dias de existência não pode ser negativo.");
        }
        this.numero = numero;
        this.titular = titular;
        this.saldo = 0.0;
        this.ativa = true;
        this.vip = false;
        this.diasDeExistencia = diasDeExistencia;
    }


    public void depositar(double valor) {
        validarContaAtiva();
        if (valor <= 0) {
            throw new IllegalArgumentException("Valor de depósito deve ser positivo.");
        }
        this.saldo += valor;
    }


    public void sacar(double valor) {
        validarContaAtiva();

        if (valor <= 0) {
            throw new IllegalArgumentException("Valor de saque deve ser positivo.");
        }
        if (valor > saldo) {
            throw new IllegalArgumentException("Saldo insuficiente.");
        }
        if (valor > LIMITE_SAQUE_SEM_RESTRICAO && diasDeExistencia < DIAS_MINIMOS_PARA_SAQUE_ALTO) {
            throw new IllegalArgumentException(
                    "Saques acima de R$ 1.000,00 exigem conta com mais de 30 dias.");
        }

        this.saldo -= valor;
    }


    public void transferir(ContaBancaria destino, double valor) {
        if (destino == null) {
            throw new IllegalArgumentException("Conta de destino não pode ser nula.");
        }
        if (!destino.isAtiva()) {
            throw new IllegalArgumentException("Conta de destino está inativa.");
        }
        // sacar já valida se esta conta está ativa e se o saldo é suficiente
        this.sacar(valor);
        destino.depositar(valor);
    }

    public void aplicarRendimento() {
        validarContaAtiva();
        double taxa = vip ? TAXA_RENDIMENTO_VIP : TAXA_RENDIMENTO_PADRAO;
        this.saldo += this.saldo * taxa;
    }


    public void encerrar() {
        if (!ativa) {
            throw new IllegalStateException("Conta já está encerrada.");
        }
        this.ativa = false;
    }


    private void validarContaAtiva() {
        if (!ativa) {
            throw new IllegalStateException("Operação negada: conta inativa.");
        }
    }


    public String getNumero() {
        return numero;
    }

    public String getTitular() {
        return titular;
    }

    public double getSaldo() {
        return saldo;
    }

    public boolean isAtiva() {
        return ativa;
    }

    public boolean isVip() {
        return vip;
    }

    public int getDiasDeExistencia() {
        return diasDeExistencia;
    }


    public void setVip(boolean vip) {
        this.vip = vip;
    }

    public void setDiasDeExistencia(int dias) {
        if (dias < 0) {
            throw new IllegalArgumentException("Dias não pode ser negativo.");
        }
        this.diasDeExistencia = dias;
    }
}
