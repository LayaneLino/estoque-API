package com.example.estoque.service;

import com.example.estoque.entity.Produto;
import com.example.estoque.repository.ProdutoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;

    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    @Transactional
    public Produto cadastrar(Produto produto) {
        return produtoRepository.save(produto);
    }

    @Transactional(readOnly = true)
    public Page<Produto> listarTodos(Pageable pageable) {
        return produtoRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Produto buscarPorId(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Produto não encontrado com este ID!"));
    }

    @Transactional
    public Produto atualizar(Long id, Produto produtoAtualizado) {
        Produto produtoExistente = buscaPorIdAux(id);

        if (produtoAtualizado.getNome() != null && !produtoAtualizado.getNome().isBlank()) {
            produtoExistente.setNome(produtoAtualizado.getNome());
        }

        if (produtoAtualizado.getPreco() != null) {
            produtoExistente.setPreco(produtoAtualizado.getPreco());
        }

        if (produtoAtualizado.getEstoque() != null) {
            produtoExistente.setEstoque(produtoAtualizado.getEstoque());
        }

        return produtoRepository.save(produtoExistente);
    }

    @Transactional
    public void excluir(Long id) {
        Produto produto = buscaPorIdAux(id);

        if (!produto.getItens().isEmpty()) {
            throw new IllegalStateException("Não é possível excluir o produto pois ele está vinculado a uma venda!");
        }

        produtoRepository.delete(produto);
    }

    private Produto buscaPorIdAux(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Produto não encontrado com este ID!"));
    }

}
