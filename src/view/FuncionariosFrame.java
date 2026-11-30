/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;
import model.Funcionario;
import service.FuncionarioService;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import dao.UsuarioDAO;
import model.Usuario;
import service.LoginService;
import java.util.Arrays;
/**
 *
 * @author Aluno
 */
public class FuncionariosFrame extends javax.swing.JFrame {
    private Usuario usuarioLogado;
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FuncionariosFrame.class.getName());

    private final FuncionarioService funcionarioService =
        new FuncionarioService();
    
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    
    private int idFuncionarioEmEdicao = -1;
    
    /**
     * Creates new form FuncionariosFrame
     */
   public FuncionariosFrame() {
    this(null);
}

public FuncionariosFrame(Usuario usuario) {
    initComponents();

    this.usuarioLogado = usuario;

    setDefaultCloseOperation(
        javax.swing.WindowConstants.DISPOSE_ON_CLOSE
    );

    jButton3.addActionListener(e -> registrarFuncionario());

    jButton1.addActionListener(e -> {
        PrincipalFrame tela = new PrincipalFrame(usuarioLogado);
        tela.setLocationRelativeTo(null);
        tela.setVisible(true);
        this.dispose();
    });

    carregarFuncionarios();
}
    
    
private void registrarFuncionario() {
    
        if (idFuncionarioEmEdicao != -1) {
        atualizarFuncionario();
        return;
    }

    String nome = jTextField4.getText().trim();
    String telefone = jTextField5.getText().trim();
    String nomeUsuario = jTextField6.getText().trim();
    String cpf = jTextField1.getText().trim();
    String cargo = (String) jComboBox1.getSelectedItem();

    char[] senha = jTextField2.getText().toCharArray();

    Funcionario funcionario = new Funcionario();

    try {

        // Validar os campos
        if (nome.isEmpty() || cpf.isEmpty()
                || telefone.isEmpty() || nomeUsuario.isEmpty()
                || senha.length == 0
                || jComboBox1.getSelectedIndex() <= 0
                || cargo.trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Preencha todos os campos!",
                    "Atenção",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Verificar se o usuário já existe
        if (usuarioDAO.buscarPorUsuario(nomeUsuario) != null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Este nome de usuário já está em uso!",
                    "Atenção",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Preparar funcionário
        funcionario.setNome(nome);
        funcionario.setCpf(cpf);
        funcionario.setTelefone(telefone);
        funcionario.setCargo(cargo);

        // Cadastrar funcionário
        funcionarioService.cadastrar(funcionario);

        int idFuncionario = funcionario.getIdFuncionario();

        if (idFuncionario <= 0) {
            throw new IllegalStateException(
                    "Não foi possível recuperar o ID do funcionário."
            );
        }

        // Proteger a senha
        String senhaHash = LoginService.gerarHashSenha(senha);

        // Definir o tipo de acesso conforme o cargo
String tipo;

if (cargo.equalsIgnoreCase("GERENTE")) {
    tipo = "admin";
} else {
    tipo = "funcionario";
}

        // Criar usuário vinculado ao funcionário
        Usuario usuario = new Usuario(
                idFuncionario,
                nomeUsuario,
                senhaHash,
                tipo
        );

        usuarioDAO.cadastrar(usuario);

        JOptionPane.showMessageDialog(
                this,
                "Funcionário e usuário cadastrados com sucesso!"
        );

        // Limpar campos
        jTextField4.setText("");
        jTextField5.setText("");
        jTextField6.setText("");
        jTextField1.setText("");
        jTextField2.setText("");
        jComboBox1.setSelectedIndex(0);

        // Atualizar tabela
        
        
        
        carregarFuncionarios();

    } catch (Exception e) {

        // Tentar desfazer o cadastro do funcionário
        if (funcionario.getIdFuncionario() > 0) {
            try {
                funcionarioService.excluir(
                        funcionario.getIdFuncionario()
                );
            } catch (Exception erroRollback) {
                e.addSuppressed(erroRollback);
            }
        }

        JOptionPane.showMessageDialog(
                this,
                "Erro ao cadastrar: " + e.getMessage(),
                "Erro",
                JOptionPane.ERROR_MESSAGE
        );

    } finally {
        Arrays.fill(senha, '\0');
    }
}

private void atualizarFuncionario() {

    char[] senha = jTextField2.getText().toCharArray();

    try {
        String nome = jTextField4.getText().trim();
        String cpf = jTextField1.getText().trim();
        String telefone = jTextField5.getText().trim();
        String nomeUsuario = jTextField6.getText().trim();
        String cargo = (String) jComboBox1.getSelectedItem();

        if (nome.isEmpty() || cpf.isEmpty()
                || telefone.isEmpty() || nomeUsuario.isEmpty()
                || jComboBox1.getSelectedIndex() <= 0
                || cargo.trim().isEmpty()) {

            JOptionPane.showMessageDialog(this, "Preencha todos os campos!");
            return;
        }

        Funcionario funcionario =
                funcionarioService.buscarPorId(idFuncionarioEmEdicao);

        if (funcionario == null) {
            JOptionPane.showMessageDialog(this, "Funcionário não encontrado.");
            return;
        }

        funcionario.setNome(nome);
        funcionario.setCpf(cpf);
        funcionario.setTelefone(telefone);
        funcionario.setCargo(cargo);

        Usuario usuario = null;

        for (Usuario u : usuarioDAO.listar()) {
            if (u.getIdFuncionario() == idFuncionarioEmEdicao) {
                usuario = u;
                break;
            }
        }

        if (usuario == null) {
            JOptionPane.showMessageDialog(this, "Conta de usuário não encontrada.");
            return;
        }

        Usuario usuarioExistente = usuarioDAO.buscarPorUsuario(nomeUsuario);

        if (usuarioExistente != null
                && usuarioExistente.getIdFuncionario() != idFuncionarioEmEdicao) {

            JOptionPane.showMessageDialog(this, "Este nome de usuário já está em uso!");
            return;
        }

        funcionarioService.atualizar(funcionario);

        usuario.setUsuario(nomeUsuario);

        if (senha.length > 0) {
            usuario.setSenha(LoginService.gerarHashSenha(senha));
        }

        usuario.setTipo(cargo.equalsIgnoreCase("GERENTE")
                ? "admin" : "funcionario");

        usuarioDAO.atualizar(usuario);

        JOptionPane.showMessageDialog(this, "Funcionário atualizado com sucesso!");

        idFuncionarioEmEdicao = -1;

        jTextField4.setText("");
        jTextField1.setText("");
        jTextField5.setText("");
        jTextField6.setText("");
        jTextField2.setText("");
        jComboBox1.setSelectedIndex(0);

        carregarFuncionarios();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(
                this,
                "Erro ao atualizar funcionário: " + e.getMessage(),
                "Erro",
                JOptionPane.ERROR_MESSAGE
        );
    } finally {
        Arrays.fill(senha, '\0');
    }
}

private void excluirFuncionario() {

    int linha = jTable1.getSelectedRow();

    if (linha == -1) {
        JOptionPane.showMessageDialog(
                this,
                "Selecione um funcionário na tabela."
        );
        return;
    }

    String cpf = jTable1.getValueAt(linha, 1).toString();

    int confirmacao = JOptionPane.showConfirmDialog(
            this,
            "Tem certeza que deseja excluir este funcionário?",
            "Confirmar exclusão",
            JOptionPane.YES_NO_OPTION
    );

    if (confirmacao != JOptionPane.YES_OPTION) {
        return;
    }

    try {

        Funcionario funcionario =
                funcionarioService.buscarPorCpf(cpf);

        if (funcionario == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Funcionário não encontrado."
            );
            return;
        }

        int idFuncionario = funcionario.getIdFuncionario();

        for (Usuario usuario : usuarioDAO.listar()) {
            if (usuario.getIdFuncionario() == idFuncionario) {
                usuarioDAO.excluir(usuario.getIdUsuario());
                break;
            }
        }

        funcionarioService.excluir(idFuncionario);

        JOptionPane.showMessageDialog(
                this,
                "Funcionário excluído com sucesso!"
        );

        carregarFuncionarios();

    } catch (Exception e) {

        JOptionPane.showMessageDialog(
                this,
                "Erro ao excluir funcionário: " + e.getMessage(),
                "Erro",
                JOptionPane.ERROR_MESSAGE
        );
    }
}

private void carregarFuncionarios() {

    try {
        List<Funcionario> funcionarios = funcionarioService.listar();

        DefaultTableModel modelo =
                (DefaultTableModel) jTable1.getModel();

        modelo.setRowCount(0);

        for (Funcionario funcionario : funcionarios) {

            modelo.addRow(new Object[]{
                funcionario.getNome(),
                funcionario.getCpf(),
                funcionario.getCargo(),
                funcionario.getTelefone()
            });
        }

        lblTotalFuncionarios.setText(
                String.valueOf(funcionarios.size())
        );

    } catch (Exception e) {

        JOptionPane.showMessageDialog(
                this,
                "Erro ao carregar funcionários: " + e.getMessage(),
                "Erro",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jButton2 = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        lblTotalFuncionarios = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        jTextField4 = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jTextField5 = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        jTextField6 = new javax.swing.JTextField();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel11 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jButton2.setBackground(new java.awt.Color(102, 0, 0));
        jButton2.setFont(new java.awt.Font("Segoe UI Black", 0, 12)); // NOI18N
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setText("Editar");
        jButton2.addActionListener(this::jButton2ActionPerformed);
        getContentPane().add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 370, -1, -1));

        jPanel1.setBackground(new java.awt.Color(204, 204, 204));
        jPanel1.setBorder(javax.swing.BorderFactory.createEtchedBorder(javax.swing.border.EtchedBorder.RAISED, java.awt.Color.red, java.awt.Color.black));
        jPanel1.setForeground(new java.awt.Color(102, 0, 0));
        jPanel1.setAlignmentX(1.0F);
        jPanel1.setAlignmentY(1.0F);

        lblTotalFuncionarios.setBackground(new java.awt.Color(102, 0, 0));
        lblTotalFuncionarios.setFont(new java.awt.Font("Segoe UI Black", 1, 18)); // NOI18N
        lblTotalFuncionarios.setForeground(new java.awt.Color(102, 0, 0));
        lblTotalFuncionarios.setText("00");

        jLabel4.setBackground(new java.awt.Color(102, 0, 0));
        jLabel4.setFont(new java.awt.Font("Segoe UI Black", 1, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(102, 0, 0));
        jLabel4.setText("Total de funcionários");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 261, Short.MAX_VALUE)
                .addComponent(lblTotalFuncionarios, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(lblTotalFuncionarios))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 90, 550, 30));

        jLabel2.setFont(new java.awt.Font("Segoe UI Black", 1, 48)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Funcionários");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(318, 6, 330, 60));

        jButton1.setBackground(new java.awt.Color(102, 0, 0));
        jButton1.setFont(new java.awt.Font("Segoe UI Black", 0, 14)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Menu Principal");
        jButton1.addActionListener(this::jButton1ActionPerformed);
        getContentPane().add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 40, 150, 30));

        jLabel6.setFont(new java.awt.Font("Segoe UI Black", 0, 12)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("CPF:");
        getContentPane().add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 140, 190, 20));

        jTextField2.setBackground(new java.awt.Color(102, 0, 0));
        jTextField2.setFont(new java.awt.Font("Segoe UI Black", 0, 12)); // NOI18N
        jTextField2.setForeground(new java.awt.Color(255, 255, 255));
        jTextField2.addActionListener(this::jTextField2ActionPerformed);
        getContentPane().add(jTextField2, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 240, 250, -1));

        jLabel3.setFont(new java.awt.Font("Segoe UI Black", 0, 12)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Senha:");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 220, 190, 20));

        jLabel7.setFont(new java.awt.Font("Segoe UI Black", 0, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Cargo:");
        getContentPane().add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 180, 190, 20));

        jLabel5.setFont(new java.awt.Font("Segoe UI Black", 3, 24)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Funcionários Cadastrados:");
        jLabel5.setToolTipText("");
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 290, 330, -1));

        jTextField1.setBackground(new java.awt.Color(102, 0, 0));
        jTextField1.setFont(new java.awt.Font("Segoe UI Black", 0, 12)); // NOI18N
        jTextField1.setForeground(new java.awt.Color(255, 255, 255));
        getContentPane().add(jTextField1, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 160, 250, -1));

        jLabel8.setFont(new java.awt.Font("Segoe UI Black", 0, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Nome Completo:");
        getContentPane().add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 140, 190, 20));

        jTextField4.setBackground(new java.awt.Color(102, 0, 0));
        jTextField4.setFont(new java.awt.Font("Segoe UI Black", 0, 12)); // NOI18N
        jTextField4.setForeground(new java.awt.Color(255, 255, 255));
        getContentPane().add(jTextField4, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 160, 250, -1));

        jLabel9.setFont(new java.awt.Font("Segoe UI Black", 0, 12)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("Telefone:");
        getContentPane().add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 180, 190, 20));

        jTextField5.setBackground(new java.awt.Color(102, 0, 0));
        jTextField5.setFont(new java.awt.Font("Segoe UI Black", 0, 12)); // NOI18N
        jTextField5.setForeground(new java.awt.Color(255, 255, 255));
        jTextField5.addActionListener(this::jTextField5ActionPerformed);
        getContentPane().add(jTextField5, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 200, 250, -1));

        jLabel10.setFont(new java.awt.Font("Segoe UI Black", 0, 12)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 255, 255));
        jLabel10.setText("Nome de Usuário:");
        getContentPane().add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 220, 190, 20));

        jTextField6.setBackground(new java.awt.Color(102, 0, 0));
        jTextField6.setFont(new java.awt.Font("Segoe UI Black", 0, 12)); // NOI18N
        jTextField6.setForeground(new java.awt.Color(255, 255, 255));
        jTextField6.addActionListener(this::jTextField6ActionPerformed);
        getContentPane().add(jTextField6, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 240, 250, -1));

        jComboBox1.setBackground(new java.awt.Color(102, 0, 0));
        jComboBox1.setFont(new java.awt.Font("Segoe UI Black", 0, 12)); // NOI18N
        jComboBox1.setForeground(new java.awt.Color(255, 255, 255));
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Cargo do Usuário...", "GERENTE", "VENDEDOR", " " }));
        jComboBox1.addActionListener(this::jComboBox1ActionPerformed);
        getContentPane().add(jComboBox1, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 200, 250, -1));

        jLabel11.setFont(new java.awt.Font("Segoe UI Black", 3, 24)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(255, 255, 255));
        jLabel11.setText("Cadastro de funcionário:");
        jLabel11.setToolTipText("");
        getContentPane().add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 110, 330, -1));

        jPanel2.setBackground(new java.awt.Color(102, 0, 0));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255)));
        jPanel2.setForeground(new java.awt.Color(255, 255, 255));

        jScrollPane1.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        jScrollPane1.setViewportBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255)));
        jScrollPane1.setPreferredSize(new java.awt.Dimension(100, 800));

        jTable1.setBackground(new java.awt.Color(102, 0, 0));
        jTable1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255)));
        jTable1.setFont(new java.awt.Font("Segoe UI Black", 0, 12)); // NOI18N
        jTable1.setForeground(new java.awt.Color(255, 255, 255));
        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Nome", "CPF", "Cargo", "Telefone"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 518, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 198, Short.MAX_VALUE)
        );

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 320, 520, 200));

        jButton3.setBackground(new java.awt.Color(102, 0, 0));
        jButton3.setFont(new java.awt.Font("Segoe UI Black", 0, 12)); // NOI18N
        jButton3.setForeground(new java.awt.Color(255, 255, 255));
        jButton3.setText("Registrar");
        getContentPane().add(jButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 270, -1, -1));

        jButton4.setBackground(new java.awt.Color(102, 0, 0));
        jButton4.setFont(new java.awt.Font("Segoe UI Black", 0, 12)); // NOI18N
        jButton4.setForeground(new java.awt.Color(255, 255, 255));
        jButton4.setText("Excluir");
        jButton4.addActionListener(this::jButton4ActionPerformed);
        getContentPane().add(jButton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 400, -1, -1));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/view/Funcionarios.png"))); // NOI18N
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 960, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jComboBox1ActionPerformed

    private void jTextField5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField5ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField5ActionPerformed

    private void jTextField6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField6ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField6ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
int linha = jTable1.getSelectedRow();

if (linha == -1) {
    JOptionPane.showMessageDialog(this, "Selecione um funcionário na tabela.");
    return;
}

String cpf = jTable1.getValueAt(linha, 1).toString();

try {
    Funcionario funcionario = funcionarioService.buscarPorCpf(cpf);

    if (funcionario == null) {
        JOptionPane.showMessageDialog(this, "Funcionário não encontrado.");
        return;
    }

    idFuncionarioEmEdicao = funcionario.getIdFuncionario();

    jTextField4.setText(funcionario.getNome());
    jTextField1.setText(funcionario.getCpf());
    jTextField5.setText(funcionario.getTelefone());
    jComboBox1.setSelectedItem(funcionario.getCargo());

    for (Usuario usuario : usuarioDAO.listar()) {
        if (usuario.getIdFuncionario() == idFuncionarioEmEdicao) {
            jTextField6.setText(usuario.getUsuario());
            break;
        }
    }

    jTextField2.setText("");

} catch (Exception e) {
    JOptionPane.showMessageDialog(this, "Erro ao carregar funcionário: " + e.getMessage());

}    }//GEN-LAST:event_jButton2ActionPerformed

    private void jTextField2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField2ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        excluirFuncionario();
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        PrincipalFrame principal = new PrincipalFrame(usuarioLogado);
principal.setLocationRelativeTo(null);
principal.setVisible(true);
this.dispose();
    }//GEN-LAST:event_jButton1ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FuncionariosFrame().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JTextField jTextField6;
    private javax.swing.JLabel lblTotalFuncionarios;
    // End of variables declaration//GEN-END:variables
}