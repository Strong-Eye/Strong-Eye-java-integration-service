
CREATE TABLE empresas (
  id INT NOT NULL AUTO_INCREMENT,
  razao_social VARCHAR(50) NOT NULL,
  nome_fantasia VARCHAR(45),
  cnpj CHAR(14) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE (razao_social),
  UNIQUE (cnpj)
);

CREATE TABLE componentes (
  id INT NOT NULL AUTO_INCREMENT,
  nome VARCHAR(30) NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE radares (
  id INT NOT NULL AUTO_INCREMENT,
  fk_empresa INT NOT NULL,
  uuid CHAR(36) NOT NULL,
  modelo VARCHAR(50) NOT NULL,
  status TINYINT NOT NULL DEFAULT 1,
  data_cadastro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE (uuid),
  CONSTRAINT fk_radares_empresa FOREIGN KEY (fk_empresa) REFERENCES empresas(id),
  CHECK (status IN (0, 1))
);

CREATE TABLE parametros (
  fk_componente INT NOT NULL,
  fk_radar INT NOT NULL,
  valor_maximo FLOAT NOT NULL,
  valor_minimo FLOAT NOT NULL,
  PRIMARY KEY (fk_componente, fk_radar),
  CONSTRAINT fk_parametros_componente FOREIGN KEY (fk_componente) REFERENCES componentes(id) ON DELETE CASCADE,
  CONSTRAINT fk_parametros_radar FOREIGN KEY (fk_radar) REFERENCES radares(id) ON DELETE CASCADE
);

INSERT INTO empresas (razao_social, nome_fantasia, cnpj) VALUES ('Strong Eye', 'Strong Eye Tech', '12345678000199');

INSERT INTO componentes (nome) VALUES ('cpu'), ('ram'), ('disco'), ('rede');

INSERT INTO radares (fk_empresa, uuid, modelo, status) VALUES
(1, '4C4C4544-0042-3010-8050-B4C04F4E3133', 'Velsis-Pardal-01', 1),
(1, 'AAAA1111-0000-0000-0000-000000000002', 'Velsis-Pardal-02', 1),
(1, 'BBBB2222-0000-0000-0000-000000000003', 'Velsis-Desativado', 0);

INSERT INTO parametros (fk_componente, fk_radar, valor_maximo, valor_minimo) VALUES
(1, 1, 85.0, 5.0),
(2, 1, 90.0, 10.0),
(3, 1, 80.0, 0.0),
(4, 1, 50.0, 0.5),
(1, 2, 70.0, 0.0),
(2, 2, 70.0, 0.0);
