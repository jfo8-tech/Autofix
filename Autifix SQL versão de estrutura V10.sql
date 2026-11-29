create database if not exists autofix
default character set utf8mb4
default collate utf8mb4_unicode_ci;

use autofix;

create table if not exists clientes (
    id_cliente int auto_increment primary key,
    nome varchar(100) not null,
    cpf varchar(14) not null unique,
    telefone varchar(20),
    email varchar(100),
    endereco varchar(150),
    data_cadastro date not null default (current_date)
);

create table if not exists funcionarios (
    id_funcionario int auto_increment primary key,
    nome varchar(100) not null,
    cpf varchar(14) not null unique,
    telefone varchar(20),
    email varchar(100),
    cargo varchar(50) not null,
    salario decimal(10,2) not null default 0.00,
    data_admissao date not null default (current_date)
);

create table if not exists usuarios (
    id_usuario int auto_increment primary key,
    id_funcionario int not null unique,
    usuario varchar(50) not null unique,
    senha varchar(255) not null,
    tipo enum('admin', 'funcionario')
        not null default 'funcionario',

    constraint fk_usuario_funcionario
        foreign key (id_funcionario)
        references funcionarios(id_funcionario)
        on update cascade
        on delete restrict
);

create table if not exists veiculos (
    id_veiculo int auto_increment primary key,
    marca varchar(50) not null,
    modelo varchar(100) not null,
    placa varchar(10) unique,
    ano_fabricacao int not null,
    cor varchar(30),
    combustivel enum(
        'gasolina',
        'flex',
        'diesel',
        'hibrido'
    ) not null,
    quilometragem int not null default 0,
    categoria enum(
        'hatch',
        'suv',
        'picape',
        'wagon',
        'sedan'
    ) not null,
    valor decimal(10,2) not null,
    valor_estimado decimal(10,2) not null default 0.00,
    disponibilidade enum(
        'disponivel',
        'vendido',
        'reservado'
    ) not null default 'disponivel'
);

create table if not exists vendas (
    id_venda int auto_increment primary key,
    id_cliente int not null,
    id_funcionario int not null,
    id_veiculo int not null,
    data_venda date not null,
    valor_veiculo decimal(10,2) not null,
    desconto decimal(10,2) not null default 0.00,
    total decimal(10,2) not null,
    pagamento varchar(50) not null,
    venda enum(
        'concluida',
        'pendente',
        'cancelada'
    ) not null default 'pendente',

    constraint fk_venda_cliente
        foreign key (id_cliente)
        references clientes(id_cliente)
        on update cascade
        on delete restrict,

    constraint fk_venda_funcionario
        foreign key (id_funcionario)
        references funcionarios(id_funcionario)
        on update cascade
        on delete restrict,

    constraint fk_venda_veiculo
        foreign key (id_veiculo)
        references veiculos(id_veiculo)
        on update cascade
        on delete restrict
);