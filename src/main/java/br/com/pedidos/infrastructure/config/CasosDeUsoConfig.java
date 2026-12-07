package br.com.pedidos.infrastructure.config;

import br.com.pedidos.application.AdicionarItem;
import br.com.pedidos.application.AdicionarItemService;
import br.com.pedidos.application.CriarPedido;
import br.com.pedidos.application.CriarPedidoService;
import br.com.pedidos.application.Pedidos;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CasosDeUsoConfig {

    @Bean
    public CriarPedido criarPedido(Pedidos pedidos) {
        return new CriarPedidoService(pedidos);
    }

    @Bean
    public AdicionarItem adicionarItem(Pedidos pedidos) {
        return new AdicionarItemService(pedidos);
    }
}
