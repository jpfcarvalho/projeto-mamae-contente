# Diagrama de Domínio (Bounded Contexts) — Projeto Mamãe Contente

> Representação enxuta das entidades centrais e dos 3 contextos delimitados (**Comercial**, **ONG** e **Admin/Keycloak**), mantida em sincronia com o código Java 21 / Spring Boot 3.4.

```mermaid
classDiagram
    namespace Comercial {
        class Artesanato {
            +Long id
            +String nome
            +BigDecimal preco
            +Integer quantidade
            +baixarEstoque(int)
            +reporEstoque(int)
        }
        class EventoBazar {
            +Long id
            +String nome
            +LocalDateTime dataInicio
            +LocalDateTime dataFim
            +StatusEventoBazar status
        }
        class Venda {
            +Long id
            +LocalDateTime dataHora
            +BigDecimal valorTotal
            +BigDecimal valorPago
            +FormaPagamento formaPagamento
            +StatusPagamento statusPagamento
            +String nomeCliente
        }
        class ItemVenda {
            +Long id
            +Integer quantidade
            +BigDecimal precoPraticado
        }
        class DoacaoFinanceira {
            +Long id
            +BigDecimal valor
            +FormaPagamento formaPagamento
            +LocalDateTime dataHora
            +String nomeDoador
        }
    }

    namespace ONG {
        class ItemDoacao {
            +Long id
            +String nome
            +String categoria
            +Tamanho tamanho
            +Genero genero
            +Integer quantidade
            +baixarEstoque(int)
            +reporEstoque(int)
        }
        class Gestante {
            +Long id
            +String nome
            +String endereco
            +String contato
            +LocalDate dataPrevistaParto
            +LocalDate dataCadastro
        }
        class Kit {
            +Long id
            +String nomeBebe
            +LocalDate dataNascimento
            +StatusKit status
            +LocalDateTime dataCriacao
            +LocalDateTime dataEntrega
        }
        class KitItem {
            +Long id
            +Integer quantidade
        }
    }

    namespace Admin_Keycloak {
        class AdminUserService {
            +listUsers()
            +getUser(String)
            +getUserRoles(String)
            +createUser()
            +updateUser()
            +deleteUser()
            +assignRoles()
            +resetPassword()
        }
        class UserDTO {
            +String id
            +String username
            +String email
            +boolean enabled
            +List~String~ roles
        }
    }

    EventoBazar "0..1" --> "0..*" Venda : registra
    EventoBazar "0..1" --> "0..*" DoacaoFinanceira : recebe
    Venda "1" *-- "1..*" ItemVenda : itens
    ItemVenda "*" --> "1" Artesanato : produto
    Gestante "1" --> "0..*" Kit : beneficiaria
    Kit "1" *-- "0..*" KitItem : composicao
    KitItem "*" --> "1" ItemDoacao : itemEstoque
    AdminUserService ..> UserDTO : gerencia via Keycloak 26
```
