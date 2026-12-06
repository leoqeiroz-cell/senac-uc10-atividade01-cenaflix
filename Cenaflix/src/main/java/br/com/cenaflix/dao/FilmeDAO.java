package br.com.cenaflix.dao;
import br.com.cenaflix.config.Conexao;
import br.com.cenaflix.model.Filme;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Usa os nomes e tipos de colunas do script cenaflix_bd.sql fornecido. */
public final class FilmeDAO {
    public int cadastrar(Filme filme) throws SQLException {
        if(filme.getId()!=0) throw new IllegalArgumentException("O banco deve gerar o ID de um novo cadastro.");
        String sql="INSERT INTO filmes (nome,datalancamento,categoria) VALUES (?,?,?)";
        try(Connection c=Conexao.abrir();PreparedStatement comando=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
            comando.setString(1,filme.getNome());
            comando.setDate(2,Date.valueOf(filme.getDataLancamento()));
            comando.setString(3,filme.getCategoria());
            if(comando.executeUpdate()!=1)throw new SQLException("A inserção não confirmou uma linha gravada.");
            try(ResultSet chaves=comando.getGeneratedKeys()){
                if(chaves.next())return chaves.getInt(1);
                throw new SQLException("Não foi possível confirmar o ID gerado. Consulte o banco antes de reenviar.");
            }
        }
    }
    public List<Filme> listar(String nome,String categoria) throws SQLException {
        String sql="SELECT id,nome,datalancamento,categoria FROM filmes "
                +"WHERE nome LIKE ? ESCAPE '!' AND (? = '' OR categoria = ?) ORDER BY nome,id";
        String filtro=nome==null?"":nome.strip();
        filtro=filtro.replace("!","!!").replace("%","!%").replace("_","!_");
        String genero=categoria==null?"":categoria.strip();
        List<Filme> filmes=new ArrayList<>();
        try(Connection c=Conexao.abrir();PreparedStatement comando=c.prepareStatement(sql)){
            comando.setString(1,"%"+filtro+"%");comando.setString(2,genero);comando.setString(3,genero);
            try(ResultSet rs=comando.executeQuery()){
                while(rs.next())filmes.add(new Filme(rs.getInt("id"),rs.getString("nome"),
                        rs.getDate("datalancamento").toLocalDate(),rs.getString("categoria")));
            }
        }
        return filmes;
    }
}
