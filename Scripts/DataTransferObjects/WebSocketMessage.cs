using Newtonsoft.Json.Linq;

[System.Serializable]
public class WebSocketMessage
{
    public string Command { get; set; }
    public int? Id { get; set; }
    public JToken Data { get; set; } 
}