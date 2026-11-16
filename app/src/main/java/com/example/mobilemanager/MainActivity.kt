package com.example.mobilemanager

import android.app.AlertDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mobilemanager.data.local.AppDatabase
import com.example.mobilemanager.data.model.*
import com.example.mobilemanager.data.repository.ManagerRepository
import com.example.mobilemanager.viewmodel.ManagerViewModel

class MainActivity : AppCompatActivity() {
    private lateinit var vm: ManagerViewModel
    private lateinit var root: LinearLayout
    private var page = "home"
    private var activeProject: Project? = null
    private fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()
    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    private fun text(value: String, size: Float = 16f): TextView = TextView(this).apply {
        text = value; textSize = size; setPadding(
        dp(6),
        dp(10),
        dp(6),
        dp(10)
    )
    }

    private fun field(hint: String, value: String = "") =
        EditText(this).apply { this.hint = hint; setText(value); setSingleLine(true) }

    private fun button(label: String, action: () -> Unit) =
        Button(this).apply { text = label; setOnClickListener { action() } }

    private fun column() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(
        dp(16),
        dp(12),
        dp(16),
        dp(12)
    )
    }

    private fun row() = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
    }

    private fun watch(input: EditText, onChanged: (String) -> Unit) {
        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {};
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                onChanged(s?.toString().orEmpty())
            };
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun navigate(name: String) {
        page = name; render()
    }

    private fun render() {
        root = column(); setContentView(root)
        val header = row()
        if (page != "home") header.addView(button("‹ Voltar") { navigate(if (page == "tasks") "projects" else "home") })
        header.addView(
            text(
                when (page) {
                    "home" -> "MobileManager"; "projects" -> "Projetos"; "categories" -> "Categorias"; else -> activeProject?.name
                    ?: "Tarefas"
                }, 22f
            )
        )
        root.addView(header)
        when (page) {
            "home" -> home(); "projects" -> projects(); "categories" -> categories(); "tasks" -> tasks()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState); vm =
            ViewModelProvider(this)[ManagerViewModel::class.java]; vm.repository =
            ManagerRepository(AppDatabase(this)); onBackPressedDispatcher.addCallback(this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (page == "home") finish() else navigate(if (page == "tasks") "projects" else "home")
                }
            }); render()
    }

    private fun home() {
        val logo = ImageView(this).apply {
            setImageResource(android.R.drawable.ic_menu_agenda); layoutParams =
            LinearLayout.LayoutParams(-1, dp(110))
        }; root.addView(logo)
        root.addView(text("Organize seus projetos, tarefas e categorias em um só lugar.", 17f))
        root.addView(button("Projetos e tarefas") { navigate("projects") })
        root.addView(button("Gerenciar categorias") { navigate("categories") })
        val grid = GridLayout(this).apply { columnCount = 2; setPadding(0, dp(20), 0, 0) }
        listOf(
            "Projetos" to vm.projects().size,
            "Categorias" to vm.categories().size,
            "Tarefas concluídas" to vm.projects()
                .sumOf { p -> vm.tasks(p.id).count { it.completed } },
            "Total de tarefas" to vm.projects()
                .sumOf { p -> vm.tasks(p.id).size }).forEach { (label, count) ->
            grid.addView(
                text(
                    "$label\n$count",
                    18f
                ).apply {
                    setBackgroundColor(0xFFE8F0FE.toInt()); setTextColor(0xFF19345B.toInt()); setPadding(
                    dp(12),
                    dp(18),
                    dp(12),
                    dp(18)
                ); layoutParams = GridLayout.LayoutParams().apply {
                    width = dp(155); height = dp(100); setMargins(
                    dp(3),
                    dp(3),
                    dp(3),
                    dp(3)
                )
                }
                })
        }; root.addView(grid)
    }

    private fun list(items: List<Pair<String, () -> Unit>>) {
        val rv = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@MainActivity); adapter =
            object : RecyclerView.Adapter<Holder>() {
                override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
                    val view = text("", 17f); view.layoutParams =
                        RecyclerView.LayoutParams(-1, dp(76)); return Holder(view)
                }

                override fun getItemCount() = items.size
                override fun onBindViewHolder(holder: Holder, position: Int) {
                    val (label, action) = items[position]; (holder.itemView as TextView).text =
                        label; holder.itemView.setOnClickListener { action() }
                }
            }
        }; root.addView(rv, LinearLayout.LayoutParams(-1, 0, 1f))
    }

    class Holder(v: View) : RecyclerView.ViewHolder(v)

    private fun projects(query: String = "") {
        root.addView(button("+ Novo projeto") { projectDialog(null) })
        val search = field("Pesquisar projetos em tempo real", query); root.addView(search); watch(
            search
        ) { projectsRefresh(it) }
        projectItems(query)
    }

    private fun projectsRefresh(q: String) {
        val old =
            root.findViewWithTag<View>("items"); if (old != null) root.removeView(old); projectItems(
            q
        )
    }

    private fun projectItems(q: String) {
        val container = column().apply { tag = "items" }; root.addView(
            container,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )
        val projects = vm.projects(q)
        if (projects.isEmpty()) container.addView(text("Nenhum projeto encontrado."))
        projects.forEach { p ->
            val line = column(); line.addView(
            text(
                "${p.name} ${if (p.archived) "(Arquivado)" else ""}\n${p.description}",
                17f
            )
        );
            val actions = row(); actions.addView(button("Tarefas") {
            activeProject = p; navigate("tasks")
        }); actions.addView(button("Editar") { projectDialog(p) }); actions.addView(button("Excluir") {
            confirm(
                "Excluir projeto e suas tarefas?"
            ) { vm.deleteProject(p.id); render() }
        }); line.addView(actions); container.addView(line)
        }
    }

    private fun categories() {
        root.addView(button("+ Nova categoria") { categoryDialog(null) })
        val items = vm.categories()
            .map { c -> "${c.name}  •  toque para editar" to { categoryActions(c) } }; list(items)
    }

    private fun categoryActions(c: Category) {
        AlertDialog.Builder(this).setTitle(c.name).setItems(
            arrayOf(
                "Editar",
                "Excluir"
            )
        ) { _, which ->
            if (which == 0) categoryDialog(c) else confirm("Excluir a categoria ${c.name}? (Só é possível se não houver projetos vinculados.)") {
                try {
                    vm.deleteCategory(c.id); render()
                } catch (e: Exception) {
                    toast("Categoria utilizada por projetos")
                }
            }
        }.show()
    }

    private fun categoryDialog(c: Category?) {
        val input = field("Nome da categoria", c?.name ?: ""); AlertDialog.Builder(this)
            .setTitle(if (c == null) "Nova categoria" else "Editar categoria").setView(input)
            .setNegativeButton("Cancelar", null).setPositiveButton("Salvar") { _, _ ->
            val value = input.text.toString()
                .trim(); if (value.isBlank()) toast("Informe o nome") else try {
            vm.saveCategory(c?.id, value); toast("Categoria salva"); render()
        } catch (e: Exception) {
            toast("Nome já utilizado")
        }
        }.show()
    }

    private fun projectDialog(p: Project?) {
        val categories = vm.categories(); if (categories.isEmpty()) {
            toast("Cadastre uma categoria primeiro"); return
        }
        val form = column();
        val name = field("Nome do projeto", p?.name ?: "");
        val desc = field("Descrição", p?.description ?: "");
        val spinner = Spinner(this); spinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            categories.map { it.name }); spinner.setSelection(categories.indexOfFirst { it.id == p?.categoryId }
            .coerceAtLeast(0));
        val archived = CheckBox(this).apply {
            text = "Projeto arquivado"; isChecked = p?.archived ?: false
        }; form.addView(name); form.addView(desc); form.addView(text("Categoria:")); form.addView(
            spinner
        ); form.addView(archived)
        AlertDialog.Builder(this).setTitle(if (p == null) "Novo projeto" else "Editar projeto")
            .setView(form).setNegativeButton("Cancelar", null).setPositiveButton("Salvar") { _, _ ->
            val n = name.text.toString().trim(); if (n.isBlank()) toast("Nome obrigatório") else {
            vm.saveProject(
                p?.id,
                n,
                desc.text.toString(),
                categories[spinner.selectedItemPosition].id,
                archived.isChecked
            ); toast("Projeto salvo"); render()
        }
        }.show()
    }

    private fun tasks(query: String = "") {
        val p = activeProject ?: return
        root.addView(button("+ Nova tarefa") { taskDialog(null) })
        val search = field("Pesquisar tarefas em tempo real", query); root.addView(search); watch(
            search
        ) { taskRefresh(it) }; taskItems(query)
    }

    private fun taskRefresh(q: String) {
        val old =
            root.findViewWithTag<View>("items"); if (old != null) root.removeView(old); taskItems(q)
    }

    private fun taskItems(q: String) {
        val p = activeProject ?: return;
        val container = column().apply { tag = "items" }; root.addView(
            container,
            LinearLayout.LayoutParams(-1, 0, 1f)
        );
        val tasks = vm.tasks(
            p.id,
            q
        ); if (tasks.isEmpty()) container.addView(text("Nenhuma tarefa encontrada.")); tasks.forEach { t ->
            val line = column();
            val check = CheckBox(this).apply {
                text = "${t.title}  •  ${t.priority}"; isChecked =
                t.completed; setOnCheckedChangeListener { _, checked ->
                vm.saveTask(
                    t.id,
                    t.projectId,
                    t.title,
                    t.priority,
                    checked
                ); toast("Status atualizado")
            }
            }; line.addView(check);
            val actions =
                row(); actions.addView(button("Editar") { taskDialog(t) }); actions.addView(button("Excluir") {
            confirm(
                "Excluir tarefa ${t.title}?"
            ) { vm.deleteTask(t.id); render() }
        }); line.addView(actions); container.addView(line)
        }
    }

    private fun taskDialog(t: Task?) {
        val p = activeProject ?: return;
        val form = column();
        val name = field("Título da tarefa", t?.title ?: "");
        val priorities = arrayOf("Baixa", "Média", "Alta");
        val group = RadioGroup(this).apply {
            orientation = RadioGroup.HORIZONTAL
        }; priorities.forEachIndexed { index, value ->
            group.addView(RadioButton(this).apply {
                id = 100 + index; text = value; isChecked = value == (t?.priority ?: "Média")
            })
        };
        val done = CheckBox(this).apply {
            text = "Concluída"; isChecked = t?.completed ?: false
        }; form.addView(name); form.addView(text("Prioridade:")); form.addView(group); form.addView(
            done
        ); AlertDialog.Builder(this).setTitle(if (t == null) "Nova tarefa" else "Editar tarefa")
            .setView(form).setNegativeButton("Cancelar", null).setPositiveButton("Salvar") { _, _ ->
            val n = name.text.toString().trim(); if (n.isBlank()) toast("Título obrigatório") else {
            val priority =
                priorities.getOrElse(group.checkedRadioButtonId - 100) { "Média" }; vm.saveTask(
                t?.id,
                p.id,
                n,
                priority,
                done.isChecked
            ); toast("Tarefa salva"); render()
        }
        }.show()
    }

    private fun confirm(message: String, action: () -> Unit) {
        AlertDialog.Builder(this).setTitle("Confirmar exclusão").setMessage(message)
            .setNegativeButton("Cancelar", null).setPositiveButton("Excluir") { _, _ -> action() }
            .show()
    }
}
