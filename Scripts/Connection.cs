using System;
using System.Collections;
using UnityEngine;
using NativeWebSocket;
using Newtonsoft.Json;
using Newtonsoft.Json.Linq;

public class Connection : MonoBehaviour
{
    private WebSocket websocket;
    private WebSocketCommandHandler commandHandler;

    async void Start()
    {
        commandHandler = DependencyContainer.CreateCommandHandler();

        websocket = new WebSocket("ws://localhost:8080/unity/websocket");

        websocket.OnOpen += () =>
        {
            Debug.Log("WebSocket connection opened!");
        };

        websocket.OnError += (e) =>
        {
            Debug.LogError($"WebSocket error: {e}");
        };

        websocket.OnClose += (e) =>
        {
            Debug.Log("WebSocket connection closed!");
        };

        websocket.OnMessage += async (bytes) =>
        {
            var messageJson = System.Text.Encoding.UTF8.GetString(bytes);
            Debug.Log($"Received: {messageJson}");

            try
            {
                var jObject = JObject.Parse(messageJson);
                var message = new WebSocketMessage
                {
                    Command = jObject["command"]?.ToString(),
                    Id = jObject["id"]?.ToObject<int?>(),
                    Data = jObject["data"]  
                };

                if (string.IsNullOrEmpty(message.Command))
                {
                    throw new ArgumentException("Command is required");
                }

                var response = await commandHandler.HandleCommandAsync(message);
                var responseJson = JsonConvert.SerializeObject(response);
                await websocket.SendText(responseJson);
                Debug.Log($"Sent response: {responseJson}");
            }
            catch (Exception ex)
            {
                Debug.LogError($"Error processing message: {ex.Message}\n{ex.StackTrace}");
                var errorResponse = JsonConvert.SerializeObject(new { success = false, error = ex.Message });
                await websocket.SendText(errorResponse);
            }
        };

        await websocket.Connect();
    }

    void Update()
    {
#if !UNITY_WEBGL || UNITY_EDITOR
        if (websocket != null)
            websocket.DispatchMessageQueue();
#endif
    }

    private async void OnApplicationQuit()
    {
        if (websocket != null && websocket.State == WebSocketState.Open)
        {
            await websocket.Close();
        }
    }
}