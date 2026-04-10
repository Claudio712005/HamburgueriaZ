package br.com.claus.hamburgueria;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private int quantidade = 0;

    private TextView quantidadeView;
    private TextView valorTotal;
    private EditText nomeCliente;

    private CheckBox baconCheckBox;
    private CheckBox queijoCheckBox;
    private CheckBox onionRingsCheckBox;

    private final float precoHamburguer = 20f;
    private final float precoBacon = 2f;
    private final float precoQueijo = 2f;
    private final float precoOnionRings = 3f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupListeners();
        atualizarUI();
    }

    private void initViews() {
        quantidadeView = findViewById(R.id.quantidade);
        valorTotal = findViewById(R.id.valor_total);
        nomeCliente = findViewById(R.id.nome_cliente);

        baconCheckBox = findViewById(R.id.bacon);
        queijoCheckBox = findViewById(R.id.queijo);
        onionRingsCheckBox = findViewById(R.id.onion_rings);
    }

    private void setupListeners() {
        findViewById(R.id.adicionar).setOnClickListener(v -> alterarQuantidade(1));
        findViewById(R.id.subtrair).setOnClickListener(v -> alterarQuantidade(-1));
        findViewById(R.id.enviar_pedido).setOnClickListener(v -> enviarPedido());

        baconCheckBox.setOnCheckedChangeListener((b, c) -> atualizarUI());
        queijoCheckBox.setOnCheckedChangeListener((b, c) -> atualizarUI());
        onionRingsCheckBox.setOnCheckedChangeListener((b, c) -> atualizarUI());
    }

    private void alterarQuantidade(int delta) {
        quantidade = Math.max(0, quantidade + delta);
        atualizarUI();
    }

    private void atualizarUI() {
        quantidadeView.setText(String.valueOf(quantidade));
        valorTotal.setText("Valor Total: R$ " + calcularPrecoTotal());
    }

    private float calcularPrecoTotal() {
        float adicionais =
                (baconCheckBox.isChecked() ? precoBacon : 0) +
                        (queijoCheckBox.isChecked() ? precoQueijo : 0) +
                        (onionRingsCheckBox.isChecked() ? precoOnionRings : 0);

        return (precoHamburguer + adicionais) * quantidade;
    }

    private void enviarPedido() {

        String nome = nomeCliente.getText().toString().trim();

        if (nome.isEmpty()) {
            Toast.makeText(this, "Digite seu nome", Toast.LENGTH_SHORT).show();
            return;
        }

        if (quantidade == 0) {
            Toast.makeText(this, "Selecione ao menos 1 item", Toast.LENGTH_SHORT).show();
            return;
        }

        String pedido =
                "Nome: " + nome + "\n\n" +
                        "Quantidade: " + quantidade + "\n\n" +
                        "Bacon: " + (baconCheckBox.isChecked() ? "Sim" : "Não") + "\n" +
                        "Queijo: " + (queijoCheckBox.isChecked() ? "Sim" : "Não") + "\n" +
                        "Onion Rings: " + (onionRingsCheckBox.isChecked() ? "Sim" : "Não") + "\n\n" +
                        "Total: R$ " + calcularPrecoTotal();

        enviarEmail(nome, pedido);
    }

    private void enviarEmail(String nome, String pedido) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{"estudanteads2025@gmail.com"});
        intent.putExtra(Intent.EXTRA_SUBJECT, "Pedido - " + nome);
        intent.putExtra(Intent.EXTRA_TEXT, pedido);

        try {
            startActivity(Intent.createChooser(intent, "Enviar pedido"));
        } catch (Exception e) {
            Toast.makeText(this, "Nenhum app de email encontrado", Toast.LENGTH_SHORT).show();
        }
    }
}