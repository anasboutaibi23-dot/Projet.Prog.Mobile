package com.example.studentmanager;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class StudentDetailActivity extends AppCompatActivity {

    private TextView tvName, tvDept;
    private Button btnAddGrade;
    private ListView listView;
    private DatabaseHelper dbHelper;
    private Student student; // L'étudiant courant
    private List<Grade> gradeList;
    private ArrayAdapter<Grade> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_detail);

        // Récupérer les données de l'Intent
        int studentId = getIntent().getIntExtra("student_id", -1);
        String studentName = getIntent().getStringExtra("student_name");
        String studentDept = getIntent().getStringExtra("student_dept");
        student = new Student(studentId, studentName, studentDept);

        // Initialisation des vues
        tvName = findViewById(R.id.tv_student_name);
        tvDept = findViewById(R.id.tv_student_dept);
        btnAddGrade = findViewById(R.id.btn_add_grade);
        listView = findViewById(R.id.list_grades);

        // Afficher les infos de l'étudiant
        tvName.setText(student.getName());
        tvDept.setText(student.getDepartment());

        dbHelper = new DatabaseHelper(this);
        loadGrades();

        // Bouton pour ajouter une note
        btnAddGrade.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddGradeDialog();
            }
        });

        // Appui long sur une note pour la supprimer
        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                Grade grade = gradeList.get(position);
                new AlertDialog.Builder(StudentDetailActivity.this)
                        .setTitle("Supprimer")
                        .setMessage("Voulez-vous supprimer cette note ?")
                        .setPositiveButton("Oui", (dialog, which) -> {
                            boolean deleted = dbHelper.deleteGrade(grade.getId());
                            if (deleted) {
                                Toast.makeText(StudentDetailActivity.this, "Note supprimée", Toast.LENGTH_SHORT).show();
                                loadGrades();
                            }
                        })
                        .setNegativeButton("Non", null)
                        .show();
                return true;
            }
        });
    }

    // Charge la liste des notes depuis la base et met à jour l'affichage
    private void loadGrades() {
        gradeList = dbHelper.getGradesForStudent(student.getId());
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, gradeList);
        listView.setAdapter(adapter);

        // Optionnel : afficher un message si la liste est vide
        if (gradeList.isEmpty()) {
            Toast.makeText(this, "Aucune note pour cet étudiant", Toast.LENGTH_SHORT).show();
        }
    }

    // Affiche une boîte de dialogue pour saisir une note
    private void showAddGradeDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Ajouter une note");

        // Inflater le layout du dialogue
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_grade, null);
        final EditText editSubject = dialogView.findViewById(R.id.edit_subject);
        final EditText editGrade = dialogView.findViewById(R.id.edit_grade);

        builder.setView(dialogView);
        builder.setPositiveButton("Ajouter", (dialog, which) -> {
            String subject = editSubject.getText().toString().trim();
            String gradeStr = editGrade.getText().toString().trim();
            if (subject.isEmpty() || gradeStr.isEmpty()) {
                Toast.makeText(this, "Remplissez tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                double grade = Double.parseDouble(gradeStr);
                boolean success = dbHelper.addGrade(student.getId(), subject, grade);
                if (success) {
                    Toast.makeText(this, "Note ajoutée", Toast.LENGTH_SHORT).show();
                    loadGrades(); // Recharger la liste
                } else {
                    Toast.makeText(this, "Erreur lors de l'ajout", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Note invalide", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Annuler", null);
        builder.show();
    }
}