
package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Venda {

    private int idVenda;
    private int idCliente;
    private int idFuncionario;
    private int idVeiculo;
    private LocalDate dataVenda;
    private BigDecimal valorVeiculo;
    private BigDecimal desconto;
    private BigDecimal total;
    private String marcaVeiculo;
    private String modeloVeiculo;
    private String placaVeiculo;
    private String pagamento;
    private String venda;

    public Venda() {
    }

    public int getIdVenda() {
        return idVenda;
    }

    public void setIdVenda(int idVenda) {
        this.idVenda = idVenda;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public int getIdFuncionario() {
        return idFuncionario;
    }

    public void setIdFuncionario(int idFuncionario) {
        this.idFuncionario = idFuncionario;
    }

    public int getIdVeiculo() {
        return idVeiculo;
    }

    public void setIdVeiculo(int idVeiculo) {
        this.idVeiculo = idVeiculo;
    }

    public LocalDate getDataVenda() {
        return dataVenda;
    }

    public void setDataVenda(LocalDate dataVenda) {
        this.dataVenda = dataVenda;
    }

    public BigDecimal getValorVeiculo() {
        return valorVeiculo;
    }

    public void setValorVeiculo(BigDecimal valorVeiculo) {
        this.valorVeiculo = valorVeiculo;
    }

    public BigDecimal getDesconto() {
        return desconto;
    }

    public void setDesconto(BigDecimal desconto) {
        this.desconto = desconto;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public String getMarcaVeiculo() {
    return marcaVeiculo;
}

public void setMarcaVeiculo(String marcaVeiculo) {
    this.marcaVeiculo = marcaVeiculo;
}

public String getModeloVeiculo() {
    return modeloVeiculo;
}

public void setModeloVeiculo(String modeloVeiculo) {
    this.modeloVeiculo = modeloVeiculo;
}

public String getPlacaVeiculo() {
    return placaVeiculo;
}

public void setPlacaVeiculo(String placaVeiculo) {
    this.placaVeiculo = placaVeiculo;
}
    
    public String getPagamento() {
        return pagamento;
    }

    public void setPagamento(String pagamento) {
        this.pagamento = pagamento;
    }

    public String getVenda() {
        return venda;
    }

    public void setVenda(String venda) {
        this.venda = venda;
    }
}
