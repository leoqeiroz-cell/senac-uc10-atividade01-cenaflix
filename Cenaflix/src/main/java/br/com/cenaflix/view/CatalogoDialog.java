package br.com.cenaflix.view;

import br.com.cenaflix.dao.FilmeDAO;
import br.com.cenaflix.model.Filme;
import br.com.cenaflix.util.ExportadorCsv;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

/** Consulta opcional do catálogo e exportação dos resultados exibidos. */
public final class CatalogoDialog extends JDialog {
    private static final long serialVersionUID = 1L;
    private final JTextField nome = new JTextField(20);
    private final JTextField categoria = new JTextField(14);
    private final JButton pesquisar = new JButton("Pesquisar");
    private final JButton exportar = new JButton("Exportar CSV");
    private final JLabel status = new JLabel("Consultando o catálogo...");
    private final FilmesTabela modelo = new FilmesTabela();
    private final JTable tabela = new JTable(modelo);
    private ArrayList<Filme> resultado = new ArrayList<>();
    private boolean carregando;

    public CatalogoDialog(Frame dono) {
        super(dono, "Cenaflix - Catálogo de filmes", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel conteudo = new JPanel(new BorderLayout(12, 12));
        conteudo.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 4));
        JLabel rotulo = new JLabel("Nome do filme:"); rotulo.setLabelFor(nome);
        JLabel genero = new JLabel("Categoria (opcional):"); genero.setLabelFor(categoria);
        filtros.add(rotulo); filtros.add(nome); filtros.add(genero); filtros.add(categoria); filtros.add(pesquisar);
        conteudo.add(filtros, BorderLayout.NORTH);
        tabela.setAutoCreateRowSorter(true);
        tabela.setRowHeight(27);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(55);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(360);
        tabela.setDefaultRenderer(LocalDate.class, new DataRenderer());
        conteudo.add(new JScrollPane(tabela), BorderLayout.CENTER);
        JPanel rodape = new JPanel(new BorderLayout(10,0));
        rodape.add(status, BorderLayout.CENTER); rodape.add(exportar, BorderLayout.EAST);
        conteudo.add(rodape, BorderLayout.SOUTH);
        setContentPane(conteudo); setSize(900,480); setMinimumSize(new java.awt.Dimension(800,360));
        setLocationRelativeTo(dono);
        pesquisar.addActionListener(e -> consultar());
        nome.addActionListener(e -> consultar());
        categoria.addActionListener(e -> consultar());
        exportar.addActionListener(e -> exportar());
        getRootPane().setDefaultButton(pesquisar);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        consultar();
    }

    private void consultar() {
        if (carregando) return;
        String busca = nome.getText();
        String genero = categoria.getText().strip();
        ocupada(true); status.setText("Buscando filmes...");
        new SwingWorker<List<Filme>,Void>() {
            @Override protected List<Filme> doInBackground() throws Exception { return new FilmeDAO().listar(busca,genero); }
            @Override protected void done() {
                if (!isDisplayable()) return;
                ocupada(false);
                try {
                    resultado = new ArrayList<>(get()); modelo.atualizar(resultado);
                    status.setText(resultado.isEmpty() ? "Nenhum filme encontrado para esses filtros."
                            : resultado.size() + " filme(s) encontrado(s). Clique no título da coluna para ordenar.");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt(); limparResultado("Consulta interrompida.");
                } catch (ExecutionException ex) {
                    limparResultado("Não foi possível consultar. Verifique a conexão com o MySQL.");
                    JOptionPane.showMessageDialog(CatalogoDialog.this, status.getText(), "Consulta não concluída", JOptionPane.ERROR_MESSAGE);
                }
                exportar.setEnabled(!resultado.isEmpty());
            }
        }.execute();
    }

    private void limparResultado(String mensagem) {
        resultado=new ArrayList<>(); modelo.atualizar(resultado); status.setText(mensagem);
    }
    private void ocupada(boolean valor) {
        carregando=valor; pesquisar.setEnabled(!valor); nome.setEnabled(!valor);
        categoria.setEnabled(!valor); exportar.setEnabled(!valor && !resultado.isEmpty()); tabela.setEnabled(!valor);
    }
    private void exportar() {
        if (carregando || resultado.isEmpty()) return;
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Salvar resultados do catálogo");
        seletor.setFileFilter(new FileNameExtensionFilter("Arquivo CSV (*.csv)", "csv"));
        seletor.setSelectedFile(new java.io.File("catalogo_cenaflix.csv"));
        if (seletor.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION) return;
        Path arquivo=seletor.getSelectedFile().toPath();
        if (!arquivo.toString().toLowerCase(java.util.Locale.ROOT).endsWith(".csv")) arquivo=Path.of(arquivo+".csv");
        if (Files.exists(arquivo) && JOptionPane.showConfirmDialog(this,"O arquivo já existe. Deseja substituí-lo?", "Confirmar gravação",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        // Exporta exatamente as linhas visíveis, na ordem escolhida na tabela.
        List<Filme> filmes = new java.util.ArrayList<>();
        for (int i=0;i<tabela.getRowCount();i++) filmes.add(resultado.get(tabela.convertRowIndexToModel(i)));
        final Path destino=arquivo;
        ocupada(true); status.setText("Exportando os resultados...");
        new SwingWorker<Void,Void>() {
            @Override protected Void doInBackground() throws Exception { ExportadorCsv.salvar(destino,filmes); return null; }
            @Override protected void done() {
                if (!isDisplayable()) return;
                ocupada(false);
                try { get(); status.setText(filmes.size()+" filme(s) exportado(s).");
                    JOptionPane.showMessageDialog(CatalogoDialog.this,"Arquivo salvo em:\n"+destino.toAbsolutePath(),"Exportação concluída",JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException ex) { Thread.currentThread().interrupt(); status.setText("Exportação interrompida."); }
                catch (ExecutionException ex) { status.setText("Não foi possível salvar o CSV.");
                    JOptionPane.showMessageDialog(CatalogoDialog.this,"Verifique a pasta e a permissão de gravação.","Exportação não concluída",JOptionPane.ERROR_MESSAGE); }
            }
        }.execute();
    }

    private static final class DataRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID=1L;
        @Override protected void setValue(Object valor) { setText(valor instanceof LocalDate ? ((LocalDate)valor).format(DateTimeFormatter.ofPattern("dd/MM/uuuu")) : ""); }
    }
    private static final class FilmesTabela extends AbstractTableModel {
        private static final long serialVersionUID=1L;
        private ArrayList<Filme> filmes=new ArrayList<>();
        private final String[] colunas={"ID","Nome do filme","Lançamento","Categoria"};
        void atualizar(List<Filme> lista) { filmes=new ArrayList<>(lista); fireTableDataChanged(); }
        @Override public int getRowCount() { return filmes.size(); }
        @Override public int getColumnCount() { return colunas.length; }
        @Override public String getColumnName(int coluna) { return colunas[coluna]; }
        @Override public Class<?> getColumnClass(int coluna) { return coluna==0 ? Integer.class : coluna==2 ? LocalDate.class : String.class; }
        @Override public Object getValueAt(int linha,int coluna) {
            Filme filme=filmes.get(linha);
            return switch(coluna) { case 0 -> filme.getId(); case 1 -> filme.getNome(); case 2 -> filme.getDataLancamento(); default -> filme.getCategoria(); };
        }
    }
}
