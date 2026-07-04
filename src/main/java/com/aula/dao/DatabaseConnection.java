package com.aula.dao;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

public class DatabaseConnection {
    private static final String URL = "jdbc:firebirdsql://localhost:3050/C:/Biblioteca/BIBLIOTECA.FDB";
    private static final String USER = "SYSDBA";
    private static final String PASSWORD = "masterkey";

    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() {
        try {
            Class.forName("org.firebirdsql.jdbc.FBDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("Driver JDBC do Firebird nao encontrado: " + e.getMessage());
            throw new RuntimeException(e);
        }

        try {
            this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Conexao com Firebird estabelecida!");
            inicializarBanco();
        } catch (SQLException e) {
            System.err.println("Erro ao conectar ao Firebird: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Conexao fechada!");
            } catch (SQLException e) {
                System.err.println("Erro ao fechar conexao: " + e.getMessage());
            }
        }
    }

    private void inicializarBanco() {
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM RDB$RELATIONS WHERE RDB$RELATION_NAME = 'MEMBRO'");
            rs.next();
            int existe = rs.getInt(1);
            rs.close();

            if (existe == 0) {
                System.out.println("Tabelas nao encontradas. Criando tabelas...");
                executarScript("/sql/create_tables.sql");
                System.out.println("Tabelas criadas com sucesso!");
            } else {
                System.out.println("Tabelas ja existem no banco.");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao verificar tabelas: " + e.getMessage());
        }
    }

    private void executarScript(String caminho) {
        try (InputStream is = getClass().getResourceAsStream(caminho);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {

            String conteudo = reader.lines().collect(Collectors.joining("\n"));
            String[] partes = conteudo.split(";");

            for (String parte : partes) {
                String stmt = parte.trim()
                        .replaceAll("--[^\n]*", "")
                        .replaceAll("SET TERM[^\n]*", "")
                        .replaceAll("!!", "")
                        .trim();

                if (!stmt.isEmpty()
                        && !stmt.toUpperCase().startsWith("SET TERM")
                        && stmt.toUpperCase().startsWith("CREATE")) {
                    try (Statement s = connection.createStatement()) {
                        s.execute(stmt);
                    } catch (SQLException e) {
                        if (!e.getMessage().contains("already exists")) {
                            System.err.println("Erro SQL: " + e.getMessage());
                        }
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Erro ao executar script: " + e.getMessage());
        }
    }
}
