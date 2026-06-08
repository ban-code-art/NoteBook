package com.example.noteapp.ui.navigation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.noteapp.NoteApp
import com.example.noteapp.ui.notebook.NotebookListScreen
import com.example.noteapp.ui.notebook.NotebookViewModel
import com.example.noteapp.ui.note.NoteEditScreen
import com.example.noteapp.ui.note.NoteListScreen
import com.example.noteapp.ui.note.NoteViewModel
import com.example.noteapp.ui.reader.DocumentReaderScreen
import com.example.noteapp.ui.settings.SettingsScreen
import com.example.noteapp.ui.settings.SettingsViewModel
import com.example.noteapp.ui.settings.TagManagerScreen
import com.example.noteapp.ui.settings.TrashScreen
import com.example.noteapp.ui.todo.TodoEditSheet
import com.example.noteapp.ui.todo.TodoListScreen
import com.example.noteapp.ui.todo.TodoViewModel
import com.example.noteapp.util.DocumentImporter
import com.example.noteapp.util.FileTooLargeException
import com.example.noteapp.util.UnsupportedFormatException
import kotlinx.coroutines.launch
import java.io.File
import java.net.URLDecoder
import java.net.URLEncoder

// ── 路由定义 ──
sealed class Screen(val route: String) {
    object NotebookList : Screen("notebook_list")
    object NoteList : Screen("note_list/{notebookId}/{notebookName}") {
        fun createRoute(notebookId: Long, notebookName: String) =
            "note_list/$notebookId/${URLEncoder.encode(notebookName, "UTF-8")}"
    }
    object NoteEdit : Screen("note_edit/{noteId}") {
        fun createRoute(noteId: Long) = "note_edit/$noteId"
    }
    object TodoList : Screen("todo_list")
    object Settings : Screen("settings")
    object TagManager : Screen("tag_manager")
    object Trash : Screen("trash")
    object Reader : Screen("reader/{documentId}") {
        fun createRoute(documentId: Long) = "reader/$documentId"
    }
}

// ── 底部 Tab ──
data class BottomTab(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomTabs = listOf(
    BottomTab(Screen.NotebookList, "本子", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    BottomTab(Screen.TodoList, "计划", Icons.Filled.CheckCircle, Icons.Outlined.CheckCircle),
    BottomTab(Screen.Settings, "我的", Icons.Filled.Person, Icons.Outlined.Person)
)

// 需要显示底部导航栏的路由
private val bottomBarRoutes = setOf(Screen.NotebookList.route, Screen.TodoList.route, Screen.Settings.route)

private fun isBottomBarRoute(route: String?): Boolean {
    if (route == null) return false
    return route in bottomBarRoutes || route.startsWith("note_list/")
}

@Composable
fun AppNavigation(
    isDarkMode: Boolean,
    themeColorIndex: Int,
    fontSizeLevel: Int,
    customColorHex: String?,
    onToggleDarkMode: () -> Unit,
    onThemeColorChange: (Int) -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onCustomColorChange: (String) -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = isBottomBarRoute(currentRoute)

    val context = LocalContext.current
    val app = context.applicationContext as NoteApp
    val scope = rememberCoroutineScope()

    // ViewModels
    val notebookViewModel: NotebookViewModel = viewModel(
        factory = NotebookViewModel.Factory(app.notebookRepository)
    )
    val noteViewModel: NoteViewModel = viewModel(
        factory = NoteViewModel.Factory(app.noteRepository)
    )
    val todoViewModel: TodoViewModel = viewModel(
        factory = TodoViewModel.Factory(app.todoRepository)
    )
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.Factory(app.noteRepository, app.todoRepository)
    )

    // 待办编辑弹窗状态
    var showTodoSheet by remember { mutableStateOf(false) }
    var editingTodoId by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        val selected = when {
                        // "本子" tab: selected when on notebook list OR inside a notebook
                            tab.screen == Screen.NotebookList ->
                                currentRoute == Screen.NotebookList.route ||
                                currentRoute?.startsWith("note_list/") == true
                            else -> currentRoute == tab.screen.route
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.NotebookList.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // ── 笔记本列表（首页）──
            composable(Screen.NotebookList.route) {
                NotebookListScreen(
                    viewModel = notebookViewModel,
                    onNavigateToNotebook = { notebookId, notebookName ->
                        navController.navigate(Screen.NoteList.createRoute(notebookId, notebookName))
                    }
                )
            }

            // ── 笔记本内的笔记列表 ──
            composable(
                route = Screen.NoteList.route,
                arguments = listOf(
                    navArgument("notebookId") { type = NavType.LongType },
                    navArgument("notebookName") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val notebookId = backStackEntry.arguments?.getLong("notebookId") ?: 0L
                val notebookName = URLDecoder.decode(
                    backStackEntry.arguments?.getString("notebookName") ?: "笔记本", "UTF-8")

                LaunchedEffect(notebookId) {
                    noteViewModel.setNotebookId(notebookId)
                }

                // 文档数据
                val documents by app.documentRepository.getByNotebook(notebookId)
                    .collectAsState(initial = emptyList())

                // 文件选择器
                val importScope = rememberCoroutineScope()
                val filePickerLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.OpenDocument()
                ) { uri ->
                    uri?.let {
                        importScope.launch {
                            try {
                                DocumentImporter.importFile(app, it, notebookId, app.documentRepository)
                            } catch (e: UnsupportedFormatException) {
                                // Toast will be handled by caller
                            } catch (e: FileTooLargeException) {
                                // Toast will be handled by caller
                            } catch (e: Exception) {
                                // Toast will be handled by caller
                            }
                        }
                    }
                }

                NoteListScreen(
                    viewModel = noteViewModel,
                    notebookName = notebookName,
                    documents = documents,
                    onImportDocument = {
                        filePickerLauncher.launch(
                            arrayOf(
                                "text/plain",
                                "text/markdown",
                                "application/epub+zip",
                                "application/pdf"
                            )
                        )
                    },
                    onDocumentClick = { docId ->
                        navController.navigate(Screen.Reader.createRoute(docId))
                    },
                    onDeleteDocument = { doc ->
                        importScope.launch {
                            if (doc.filePath.isNotEmpty()) File(doc.filePath).delete()
                            app.documentRepository.delete(doc)
                        }
                    },
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToEdit = { noteId ->
                        navController.navigate(Screen.NoteEdit.createRoute(noteId))
                    }
                )
            }

            // ── 笔记编辑 ──
            composable(
                route = Screen.NoteEdit.route,
                arguments = listOf(navArgument("noteId") { type = NavType.LongType })
            ) { backStackEntry ->
                val noteId = backStackEntry.arguments?.getLong("noteId") ?: 0L
                NoteEditScreen(
                    noteId = noteId,
                    viewModel = noteViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // ── 待办列表 ──
            composable(Screen.TodoList.route) {
                TodoListScreen(
                    viewModel = todoViewModel,
                    onOpenEditSheet = { todo ->
                        editingTodoId = todo?.id
                        showTodoSheet = true
                    }
                )
            }

            // ── 设置 ──
            composable(Screen.Settings.route) {
                SettingsScreen(
                    isDarkMode = isDarkMode,
                    themeColorIndex = themeColorIndex,
                    fontSizeLevel = fontSizeLevel,
                    customColorHex = customColorHex,
                    onToggleDarkMode = onToggleDarkMode,
                    onThemeColorChange = onThemeColorChange,
                    onFontSizeChange = onFontSizeChange,
                    onCustomColorChange = onCustomColorChange,
                    onNavigateToTagManager = {
                        navController.navigate(Screen.TagManager.route)
                    },
                    onNavigateToTrash = {
                        navController.navigate(Screen.Trash.route)
                    },
                    settingsViewModel = settingsViewModel
                )
            }

            // ── 标签管理 ──
            composable(Screen.TagManager.route) {
                TagManagerScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // ── 回收站 ──
            composable(Screen.Trash.route) {
                TrashScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // ── 文档阅读器 ──
            composable(
                route = Screen.Reader.route,
                arguments = listOf(navArgument("documentId") { type = NavType.LongType })
            ) { backStackEntry ->
                val documentId = backStackEntry.arguments?.getLong("documentId") ?: 0L
                DocumentReaderScreen(
                    documentId = documentId,
                    documentRepo = app.documentRepository,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }

    // ── 待办编辑弹窗 ──
    if (showTodoSheet) {
        TodoEditSheet(
            viewModel = todoViewModel,
            onDismiss = { showTodoSheet = false }
        )
    }
}
