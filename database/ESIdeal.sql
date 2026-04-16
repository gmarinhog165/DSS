-- CREATE USER 'dss'@'localhost' IDENTIFIED BY 'password';
-- GRANT CREATE, ALTER, DROP, INSERT, UPDATE, DELETE, SELECT, REFERENCES, RELOAD on *.* TO 'dss'@'localhost' WITH GRANT OPTION;
SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='TRADITIONAL';

DROP SCHEMA IF EXISTS esideal;
CREATE SCHEMA esideal;
USE esideal;

-- -----------------------------------------------------
-- Table Cliente
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS Cliente(
  nif VARCHAR(10) NOT NULL,
  nome VARCHAR(45) NOT NULL,
  morada VARCHAR(45) NOT NULL,
  email VARCHAR(100) NOT NULL,
  n_telemovel INT NOT NULL,
  PRIMARY KEY (nif)
);

-- -----------------------------------------------------
-- Table Veiculo
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS Veiculo(
  matricula VARCHAR(8) NOT NULL,
  dono VARCHAR(10) NOT NULL, -- this should be the nif of the client
  tipoVeiculo VARCHAR(30) NOT NULL,
  PRIMARY KEY (matricula),
  FOREIGN KEY (dono)
    REFERENCES Cliente(nif)
);



-- -----------------------------------------------------
-- Table Funcionario
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS Funcionario(
    id INT NOT NULL,
    PRIMARY KEY (id)
);


-- -----------------------------------------------------
-- Table Registo
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS Registo(
    num INT NOT NULL,
    entrada DATETIME DEFAULT NULL,
    saida DATETIME DEFAULT NULL,
    idFunc INT,
    PRIMARY KEY (num),
    FOREIGN KEY (idFunc)
        REFERENCES esideal.Funcionario(id)
);


CREATE TABLE IF NOT EXISTS Competencia(
    id INT auto_increment,
    tipoServico VARCHAR(30) NOT NULL,
    idFunc INT NOT NULL,
    PRIMARY KEY(id),
    FOREIGN KEY(idFunc)
      REFERENCES esideal.Funcionario(id)
);


CREATE TABLE IF NOT EXISTS PostoTrabalho(
    idPosto INT NOT NULL,
    tipoServico VARCHAR(30) NOT NULL,
    idFunc INT NULL, -- Nao tenho a certeza se isto será uma FK, mas acho que não
    PRIMARY KEY(idPosto),
    FOREIGN KEY (idFunc)
        REFERENCES esideal.Funcionario(id)
);


CREATE TABLE IF NOT EXISTS Servico(
  id INT NOT NULL,
  data_inicio DATETIME DEFAULT Null, -- pode ser null porque so se vai atualizar isto quando serviço começar
 estado VARCHAR(15) NOT NULL,
  descricao VARCHAR(100) NOT NULL, -- por ex mudar pneus
  motivo_falha VARCHAR(200) DEFAULT NULL,
  matricula VARCHAR(8) NOT NULL,
  idPosto INT NULL, -- pode ser null porque caso o posto deixe de existir o servico continua
  tipoServico VARCHAR(200) NOT NULL,
  PRIMARY KEY (id),
  FOREIGN KEY (matricula)
    REFERENCES esideal.Veiculo(matricula),
  FOREIGN key (idPosto)
    REFERENCES esideal.PostoTrabalho(idPosto)
);


-- Insert sample data into Cliente table
INSERT INTO Cliente (nif, nome, morada, email, n_telemovel) 
VALUES 
  ('260485489', 'Joaquim Alberto', 'Rua das Joaninhas, n45', 'quim@sirene.pt', 919999999),
  ('260321124', 'António Pereira', 'Rua dos patos, n46', 'tonio@gmail.pt', 919123765);

-- Insert sample data into Veiculo table
INSERT INTO Veiculo (matricula, dono,tipoVeiculo) 
VALUES 
  ('41-12-JE', '260485489','business.VGasolina');
  
  INSERT INTO Veiculo (matricula, dono,tipoVeiculo) 
VALUES 
  ('50-38-VZ', '260321124','business.VGasoleo');
  
  INSERT INTO Veiculo (matricula, dono,tipoVeiculo) 
VALUES 
  ('01-TV-01', '260485489','business.VEletrico');
  
  INSERT INTO Veiculo (matricula, dono,tipoVeiculo) 
VALUES 
  ('BA-98-FP', '260321124','business.VHibrido');

-- Insert sample data into Funcionario table
INSERT INTO Funcionario (id) VALUES (1);
INSERT INTO Funcionario (id) VALUES (2);
INSERT INTO Funcionario (id) VALUES (3);
-- Insert sample data into Competencia table
INSERT INTO Competencia (tipoServico, idFunc) VALUES ('business.SGasolina', 1);
INSERT INTO Competencia (tipoServico, idFunc) VALUES ('business.SGasoleo', 1);
INSERT INTO Competencia (tipoServico, idFunc) VALUES ('business.SUniversal', 2);
INSERT INTO Competencia (tipoServico, idFunc) VALUES ('business.SEletrico', 3);
-- Insert sample data into PostoTrabalho table
INSERT INTO PostoTrabalho (idPosto, tipoServico) VALUES (1, 'business.SGasolina');
INSERT INTO PostoTrabalho (idPosto, tipoServico) VALUES (2, 'business.SEletrico');
INSERT INTO PostoTrabalho (idPosto, tipoServico) VALUES (3, 'business.SUniversal');
INSERT INTO PostoTrabalho (idPosto, tipoServico) VALUES (4, 'business.SGasoleo');


