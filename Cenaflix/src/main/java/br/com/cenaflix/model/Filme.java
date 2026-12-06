package br.com.cenaflix.model;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** ID zero representa um filme ainda não persistido; o banco gera sua identificação. */
public final class Filme implements java.io.Serializable {
    private static final long serialVersionUID=1L;
    private static final DateTimeFormatter FORMATO=DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private final int id;
    private final String nome;
    private final LocalDate dataLancamento;
    private final String categoria;
    public Filme(int id,String nome,LocalDate dataLancamento,String categoria) {
        if(id<0) throw new IllegalArgumentException("A identificação não pode ser negativa.");
        if(nome==null || nome.isBlank() || nome.strip().length()>150)
            throw new IllegalArgumentException("Informe o nome do filme, com até 150 caracteres.");
        if(dataLancamento==null || dataLancamento.getYear()<1000 || dataLancamento.getYear()>9999)
            throw new IllegalArgumentException("Informe uma data entre os anos 1000 e 9999.");
        if(categoria==null || categoria.isBlank() || categoria.strip().length()>100)
            throw new IllegalArgumentException("Informe a categoria, com até 100 caracteres.");
        this.id=id;this.nome=nome.strip();this.dataLancamento=dataLancamento;this.categoria=categoria.strip();
    }
    public static Filme novo(String nome,String data,String categoria) {
        LocalDate lancamento;
        try {
            if(data==null || !data.strip().matches("[0-9]{2}/[0-9]{2}/[0-9]{4}"))
                throw new DateTimeParseException("Formato inválido","",0);
            lancamento=LocalDate.parse(data.strip(),FORMATO);
        } catch(DateTimeParseException ex) {
            throw new IllegalArgumentException("Informe uma data existente no formato DD/MM/AAAA.");
        }
        return new Filme(0,nome,lancamento,categoria);
    }
    public int getId(){return id;}
    public String getNome(){return nome;}
    public LocalDate getDataLancamento(){return dataLancamento;}
    public String getCategoria(){return categoria;}
}
