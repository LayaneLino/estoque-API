package com.example.estoque.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name="venda")
public class Venda {

    @Id
    @Column(nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany(mappedBy = "venda", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Column(nullable = false)
    @JsonIgnoreProperties("venda")
    private List<ItemVenda> itensVenda = new ArrayList<>();

    @Column(precision = 10, scale = 2)
    private BigDecimal total;

    public Venda() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public List<ItemVenda> getItemVenda() {
        return itensVenda;
    }

    public void setItemVenda(List<ItemVenda> itemVenda) {
        this.itensVenda = itemVenda;
    }

    public void addItem(ItemVenda item) {
        itensVenda.add(item);
        item.setVenda(this);
    }

    public void calcularTotal() {
        this.total = this.itensVenda.stream()
                .map(ItemVenda::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Venda venda = (Venda) o;
        return Objects.equals(id, venda.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Venda{" +
                "id=" + id +
                ", itens=" + itensVenda +
                ", total=" + total +
                '}';
    }

}
