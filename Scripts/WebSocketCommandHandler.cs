using System.Linq;
using System.Threading.Tasks;
using Newtonsoft.Json.Linq;
using System.Collections.Generic;

public class WebSocketCommandHandler
{
    private readonly IObjectAdapter _objectAdapter;
    private readonly IEntityManager _entityManager;

    public WebSocketCommandHandler(IObjectAdapter objectAdapter, IEntityManager entityManager)
    {
        _objectAdapter = objectAdapter;
        _entityManager = entityManager;
    }

    public async Task<object> HandleCommandAsync(WebSocketMessage message)
    {
        try
        {
            return message.Command?.ToLower() switch
            {
                "createobject" => HandleCreateCommand(message),
                "modifyobject" => HandleModifyCommand(message),
                "deleteobject" => HandleDeleteCommand(message),
                "getobjectlist" => await HandleGetObjectListAsync(),
                "getobject" => await HandleGetObjectAsync(message),
                _ => new { success = false, error = $"Unknown command: {message.Command}" }
            };
        }
        catch (System.Exception ex)
        {
            return new { success = false, error = ex.Message };
        }
    }

    private object HandleCreateCommand(WebSocketMessage message)
    {
        var dataDict = ConvertJTokenToDictionary(message.Data);
        var id = _objectAdapter.CreateObject(dataDict);
        return new { success = true, id = id };
    }

    private object HandleModifyCommand(WebSocketMessage message)
    {
        var dataDict = ConvertJTokenToDictionary(message.Data);
        _objectAdapter.ModifyObject(dataDict);
        return new { success = true };
    }

    private object HandleDeleteCommand(WebSocketMessage message)
    {
        var dataDict = ConvertJTokenToDictionary(message.Data);
        _objectAdapter.DeleteObject(dataDict);
        return new { success = true };
    }

    private Task<object> HandleGetObjectListAsync()
    {
        var entities = _entityManager.GetAllEntities();
        var objectList = entities.Values
            .Where(entity => entity != null)
            .Select(entity => new
            {
                id = entity.entityId,
                name = entity.entityName,
                type = entity.entityType
            })
            .ToList();

        return Task.FromResult<object>(new { command = "objectList", objects = objectList });
    }

    private Task<object> HandleGetObjectAsync(WebSocketMessage message)
    {
        if (!message.Id.HasValue)
            return Task.FromResult<object>(new { success = false, error = "ID is required" });

        var entity = _entityManager.GetEntity(message.Id.Value);
        if (entity == null)
            return Task.FromResult<object>(new { success = false, error = $"Object with ID {message.Id} not found" });

        return Task.FromResult<object>(new
        {
            command = "objectData",
            id = entity.entityId,
            name = entity.entityName,
            type = entity.entityType,
            data = entity.GetObjectData()
        });
    }

    private Dictionary<string, object> ConvertJTokenToDictionary(JToken token)
    {
        if (token == null)
            return new Dictionary<string, object>();

        if (token is JObject jObject)
        {
            return jObject.ToObject<Dictionary<string, object>>() ?? new Dictionary<string, object>();
        }

        // Если Data не объект, а просто значение, создаем словарь с одним полем
        return new Dictionary<string, object> { { "data", token.ToObject<object>() } };
    }
}