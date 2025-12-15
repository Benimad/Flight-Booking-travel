package com.chatway.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

/**
 * Message context menu (long press on message)
 */
@Composable
fun MessageContextMenu(
    showMenu: Boolean,
    onDismiss: () -> Unit,
    onReply: () -> Unit,
    onCopy: () -> Unit,
    onForward: () -> Unit,
    onDelete: () -> Unit,
    onInfo: () -> Unit,
    isFromMe: Boolean,
    modifier: Modifier = Modifier
) {
    if (showMenu) {
        Dialog(onDismissRequest = onDismiss) {
            Card(
                modifier = modifier.fillMaxWidth(0.9f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(8.dp)
                ) {
                    // Reply
                    ContextMenuItem(
                        icon = Icons.Default.Reply,
                        text = "Reply",
                        onClick = {
                            onReply()
                            onDismiss()
                        }
                    )

                    Divider(color = Color.LightGray.copy(alpha = 0.3f))

                    // Copy
                    ContextMenuItem(
                        icon = Icons.Default.ContentCopy,
                        text = "Copy",
                        onClick = {
                            onCopy()
                            onDismiss()
                        }
                    )

                    Divider(color = Color.LightGray.copy(alpha = 0.3f))

                    // Forward
                    ContextMenuItem(
                        icon = Icons.Default.Forward,
                        text = "Forward",
                        onClick = {
                            onForward()
                            onDismiss()
                        }
                    )

                    if (isFromMe) {
                        Divider(color = Color.LightGray.copy(alpha = 0.3f))

                        // Delete
                        ContextMenuItem(
                            icon = Icons.Default.Delete,
                            text = "Delete",
                            textColor = Color.Red,
                            onClick = {
                                onDelete()
                                onDismiss()
                            }
                        )
                    }

                    Divider(color = Color.LightGray.copy(alpha = 0.3f))

                    // Info
                    ContextMenuItem(
                        icon = Icons.Default.Info,
                        text = "Info",
                        onClick = {
                            onInfo()
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ContextMenuItem(
    icon: ImageVector,
    text: String,
    textColor: Color = Color.Black,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            tint = if (textColor == Color.Red) Color.Red else Color(0xFF25D366),
            modifier = Modifier.size(24.dp)
        )

        Text(
            text = text,
            fontSize = 16.sp,
            color = textColor
        )
    }
}

/**
 * Dropdown context menu (alternative style)
 */
@Composable
fun DropdownMessageMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    onReply: () -> Unit,
    onCopy: () -> Unit,
    onForward: () -> Unit,
    onDelete: () -> Unit,
    isFromMe: Boolean,
    modifier: Modifier = Modifier
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        offset = DpOffset(0.dp, 0.dp),
        modifier = modifier
    ) {
        DropdownMenuItem(
            text = { Text("Reply") },
            onClick = {
                onReply()
                onDismissRequest()
            },
            leadingIcon = {
                Icon(
                    Icons.Default.Reply,
                    contentDescription = "Reply",
                    tint = Color(0xFF25D366)
                )
            }
        )

        DropdownMenuItem(
            text = { Text("Copy") },
            onClick = {
                onCopy()
                onDismissRequest()
            },
            leadingIcon = {
                Icon(
                    Icons.Default.ContentCopy,
                    contentDescription = "Copy",
                    tint = Color(0xFF25D366)
                )
            }
        )

        DropdownMenuItem(
            text = { Text("Forward") },
            onClick = {
                onForward()
                onDismissRequest()
            },
            leadingIcon = {
                Icon(
                    Icons.Default.Forward,
                    contentDescription = "Forward",
                    tint = Color(0xFF25D366)
                )
            }
        )

        if (isFromMe) {
            DropdownMenuItem(
                text = { Text("Delete", color = Color.Red) },
                onClick = {
                    onDelete()
                    onDismissRequest()
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color.Red
                    )
                }
            )
        }
    }
}

/**
 * Delete confirmation dialog
 */
@Composable
fun DeleteMessageDialog(
    showDialog: Boolean,
    onConfirm: (deleteForEveryone: Boolean) -> Unit,
    onDismiss: () -> Unit,
    isFromMe: Boolean
) {
    if (showDialog) {
        AlertDialog(
            onDismissRequest = onDismiss,
            icon = {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color.Red,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Delete Message?",
                    fontSize = 20.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isFromMe) {
                        "Do you want to delete this message for everyone or just for yourself?"
                    } else {
                        "This message will be deleted for you."
                    },
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            },
            confirmButton = {
                if (isFromMe) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onConfirm(true) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Red
                            )
                        ) {
                            Text("Delete for Everyone")
                        }

                        OutlinedButton(
                            onClick = { onConfirm(false) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Delete for Me", color = Color.Red)
                        }
                    }
                } else {
                    Button(
                        onClick = { onConfirm(false) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Red
                        )
                    ) {
                        Text("Delete")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }
}

/**
 * Forward message dialog
 */
@Composable
fun ForwardMessageDialog(
    showDialog: Boolean,
    onForward: (List<String>) -> Unit,
    onDismiss: () -> Unit,
    contacts: List<ContactItem> = emptyList()
) {
    var selectedContacts by remember { mutableStateOf(setOf<String>()) }

    if (showDialog) {
        Dialog(onDismissRequest = onDismiss) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.7f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Forward to",
                            fontSize = 20.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        )

                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }

                    Divider()

                    // Contact list
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        contacts.forEach { contact ->
                            ContactCheckboxItem(
                                contact = contact,
                                isSelected = selectedContacts.contains(contact.id),
                                onToggle = {
                                    selectedContacts = if (selectedContacts.contains(contact.id)) {
                                        selectedContacts - contact.id
                                    } else {
                                        selectedContacts + contact.id
                                    }
                                }
                            )
                        }
                    }

                    Divider()

                    // Footer
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }

                        Button(
                            onClick = {
                                onForward(selectedContacts.toList())
                                onDismiss()
                            },
                            modifier = Modifier.weight(1f),
                            enabled = selectedContacts.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF25D366)
                            )
                        ) {
                            Text("Forward (${selectedContacts.size})")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactCheckboxItem(
    contact: ContactItem,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Checkbox(
            checked = isSelected,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(
                checkedColor = Color(0xFF25D366)
            )
        )

        Box(
            modifier = Modifier
                .size(40.dp)
                .background(Color(0xFF25D366).copy(alpha = 0.1f), androidx.compose.foundation.shape.CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = contact.name.first().toString().uppercase(),
                fontSize = 16.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = Color(0xFF25D366)
            )
        }

        Text(
            text = contact.name,
            fontSize = 16.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

data class ContactItem(
    val id: String,
    val name: String,
    val photoUrl: String = ""
)

/**
 * Message info dialog
 */
@Composable
fun MessageInfoDialog(
    showDialog: Boolean,
    onDismiss: () -> Unit,
    sentTime: String,
    deliveredTime: String?,
    readTime: String?
) {
    if (showDialog) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(
                    text = "Message Info",
                    fontSize = 20.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InfoRow(icon = Icons.Default.Send, label = "Sent", time = sentTime)
                    deliveredTime?.let {
                        InfoRow(icon = Icons.Default.DoneAll, label = "Delivered", time = it)
                    }
                    readTime?.let {
                        InfoRow(icon = Icons.Default.DoneAll, label = "Read", time = it, isRead = true)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismiss) {
                    Text("Close", color = Color(0xFF25D366))
                }
            }
        )
    }
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    label: String,
    time: String,
    isRead: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isRead) Color(0xFF25D366) else Color.Gray,
            modifier = Modifier.size(20.dp)
        )

        Column {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
            )
            Text(
                text = time,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}
