using System;
using System.Threading.Tasks;
public interface IWebSocketService
{
    event Action<string> OnMessageReceived;
    Task SendMessageAsync(string message);
    Task ConnectAsync();
    Task DisconnectAsync();
}