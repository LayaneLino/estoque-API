package com.example.estoque.service;

import com.example.estoque.entity.ItemVenda;
import com.example.estoque.entity.Produto;
import com.example.estoque.entity.Venda;
import com.example.estoque.repository.VendaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VendaService {

    private final VendaRepository vendaRepository;
    private final ProdutoService produtoService;

    public VendaService(VendaRepository vendaRepository, ProdutoService produtoService) {
        this.vendaRepository = vendaRepository;
        this.produtoService = produtoService;
    }

    public Venda vender(Venda vendaRequest){
        Venda venda = new Venda();

        for (ItemVenda itemRequest : vendaRequest.getItemVenda()) {
            Produto produto = produtoService.buscarPorId(itemRequest.getProduto().getId());

            produto.baixarEstoque(itemRequest.getQuantidade());

            ItemVenda item = new ItemVenda();
            item.setPrecoUnitario(produto.getPreco());
            item.setVenda(venda);
            item.setProduto(produto);
            item.setQuantidade(itemRequest.getQuantidade());

            venda.getItemVenda().add(item);
        }
        venda.calcularTotal();
        return vendaRepository.save(venda);
    }

    @Transactional(readOnly = true)
    public Page<Venda> listarTodas(Pageable pageable) {
        return vendaRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Venda buscarPorId(Long id) {
        return vendaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Venda não encontrada com este ID!"));
    }

    @Transactional
    public void excluirVenda(Long id) {
        Venda venda = buscaPorIdAux(id);

        for (ItemVenda item : venda.getItemVenda()) {
            Produto produto = item.getProduto();
            produto.devolverEstoque(item.getQuantidade());
        }
        vendaRepository.delete(venda);
    }

    private Venda buscaPorIdAux(Long id) {
        return vendaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Venda não encontrada com este ID!"));
    }

}
