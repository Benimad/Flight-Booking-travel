const functions = require('firebase-functions');
const admin = require('firebase-admin');

admin.initializeApp();

exports.sendMessageNotification = functions.firestore
    .document('messages/{conversationId}/{messageId}')
    .onCreate(async (snap, context) => {
        try {
            const messageData = snap.data();
            const conversationId = context.params.conversationId;
            
            const conversationRef = admin.firestore()
                .collection('conversations')
                .doc(conversationId);
            
            const conversationDoc = await conversationRef.get();
            if (!conversationDoc.exists) return null;
            
            const conversation = conversationDoc.data();
            const participants = conversation.users || [];
            
            const recipientId = participants.find(userId => userId !== messageData.senderId);
            if (!recipientId) return null;
            
            const recipientDoc = await admin.firestore()
                .collection('users')
                .doc(recipientId)
                .get();
                
            if (!recipientDoc.exists) return null;
            
            const recipient = recipientDoc.data();
            const fcmToken = recipient.fcmToken;
            
            if (!fcmToken) return null;
            
            const senderDoc = await admin.firestore()
                .collection('users')
                .doc(messageData.senderId)
                .get();
                
            if (!senderDoc.exists) return null;
            
            const sender = senderDoc.data();
            
            const notificationPayload = {
                data: {
                    senderId: messageData.senderId,
                    senderName: sender.name || 'Utilisateur',
                    senderPhoto: sender.photoUrl || '',
                    messageText: messageData.text || 'Photo',
                    conversationId: conversationId,
                    timestamp: messageData.timestamp.toString()
                },
                android: {
                    priority: 'high',
                    notification: {
                        channelId: 'chatway_messages',
                        icon: 'ic_notification',
                        color: '#25D366',
                        sound: 'default'
                    }
                }
            };
            
            const response = await admin.messaging().sendToDevice(fcmToken, notificationPayload);
            return response;
            
        } catch (error) {
            console.error('Error sending notification:', error);
            return null;
        }
    });

exports.updateUserStatus = functions.auth.user().onCreate(async (user) => {
    try {
        await admin.firestore()
            .collection('users')
            .doc(user.uid)
            .set({
                isOnline: true,
                lastSeen: admin.firestore.FieldValue.serverTimestamp()
            }, { merge: true });
    } catch (error) {
        console.error('Error updating user status:', error);
    }
});