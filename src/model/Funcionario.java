package model;

import exception.RegraNegocioException;

import java.time.LocalDate;
import java.time.Period;

public abstract class Funcionario extends Pessoa {
    private double salarioBase;
    private LocalDate dataAdmissao;

    public Funcionario(int id, String nome, String cpf, LocalDate dataNascimento, String telefone,
                       double salarioBase, LocalDate dataAdmissao) {
        super(id, nome, cpf, dataNascimento, telefone);
        // regra de negócio: funcionário (instrutor, recepcionista, administrativo) é sempre maior de idade
        if (!ehMaiorDeIdade(dataNascimento)) {
            throw new RegraNegocioException("Funcionário precisa ter 18 anos ou mais.");
        }
        this.salarioBase = salarioBase;
        this.dataAdmissao = dataAdmissao;
    }

    // usado aqui e pelo menu, para conferir a idade logo depois de digitada
    public static boolean ehMaiorDeIdade(LocalDate nascimento) {
        return nascimento != null && Period.between(nascimento, LocalDate.now()).getYears() >= 18;
    }

    // cada um calcula do seu jeito (polimorfismo)
    public abstract double calcularSalario();

    public double getSalarioBase() {
        return salarioBase;
    }

    public void setSalarioBase(double salarioBase) {
        this.salarioBase = salarioBase;
    }

    public LocalDate getDataAdmissao() {
        return dataAdmissao;
    }

    public void setDataAdmissao(LocalDate dataAdmissao) {
        this.dataAdmissao = dataAdmissao;
    }
}
