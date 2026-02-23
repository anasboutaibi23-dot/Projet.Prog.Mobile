package com.example.studentmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // Déclaration des vues
    private EditText editName, editDept;
    private Button btnAdd;
    private ListView listView;

    // Base de données
    private DatabaseHelper dbHelper;

    // Données
    private List<Student> studentList;
    private ArrayAdapter<Student> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Lie le layout XML

        // Initialisation des vues avec findViewById
        editName = findViewById(R.id.edit_name);
        editDept = findViewById(R.id.edit_department);
        btnAdd = findViewById(R.id.btn_add);
        listView = findViewById(R.id.list_students);

        // Initialisation du helper
        dbHelper = new DatabaseHelper(this);

        // Charger la liste des étudiants
        loadStudents();

        // Gestion du clic sur le bouton Ajouter
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = editName.getText().toString().trim();
                String dept = editDept.getText().toString().trim();

                if (name.isEmpty() || dept.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Remplissez tous les champs", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Appel à la base de données
                boolean success = dbHelper.addStudent(name, dept);
                if (success) {
                    Toast.makeText(MainActivity.this, "Étudiant ajouté", Toast.LENGTH_SHORT).show();
                    editName.setText("");
                    editDept.setText("");
                    loadStudents(); // Recharger la liste
                } else {
                    Toast.makeText(MainActivity.this, "Erreur lors de l'ajout", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Clic simple sur un étudiant : ouvre l'activité de détail (notes)
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Student student = studentList.get(position);
                Intent intent = new Intent(MainActivity.this, StudentDetailActivity.class);
                intent.putExtra("student_id", student.getId());
                intent.putExtra("student_name", student.getName());
                intent.putExtra("student_dept", student.getDepartment());
                startActivity(intent);
            }
        });

        // Appui long sur un étudiant : suppression (avec confirmation)
        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                Student student = studentList.get(position);
                // Boîte de dialogue de confirmation
                new androidx.appcompat.app.AlertDialog.Builder(MainActivity.this)
                        .setTitle("Supprimer")
                        .setMessage("Voulez-vous supprimer cet étudiant ?")
                        .setPositiveButton("Oui", (dialog, which) -> {
                            boolean deleted = dbHelper.deleteStudent(student.getId());
                            if (deleted) {
                                Toast.makeText(MainActivity.this, "Étudiant supprimé", Toast.LENGTH_SHORT).show();
                                loadStudents();
                            }
                        })
                        .setNegativeButton("Non", null)
                        .show();
                return true; // Indique que l'événement est consommé
            }
        });
    }

    // Méthode pour charger la liste des étudiants depuis la base et mettre à jour l'affichage
    private void loadStudents() {
        studentList = dbHelper.getAllStudents();
        // Utilisation d'un ArrayAdapter simple pour afficher les étudiants (toString() sera utilisé)
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, studentList);
        listView.setAdapter(adapter);
    }
}