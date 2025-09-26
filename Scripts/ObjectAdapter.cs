using System;
using System.Collections.Generic;
using UnityEngine;

public class ObjectAdapter : IObjectAdapter
{
    private readonly IEntityManager _entityManager;
    private readonly IEntityDataParser _dataParser;

    public ObjectAdapter(IEntityManager entityManager, IEntityDataParser dataParser)
    {
        _entityManager = entityManager;
        _dataParser = dataParser;
    }

    public int CreateObject(Dictionary<string, object> json)
    {
        try
        {
            var settings = _dataParser.ParseEntitySettings(json);
            var position = settings.Position ?? Vector3.zero;
            var type = settings.Type ?? "Cube";
            var name = settings.Name ?? string.Empty;

            var entity = _entityManager.CreateEntity(type, name, position);

            if (entity == null)
                throw new InvalidOperationException("Failed to create entity");

            ApplyEntitySettings(entity, settings);
            return entity.entityId;
        }
        catch (Exception e)
        {
            throw new AdapterException($"Error creating object: {e.Message}", e);
        }
    }

    public void ModifyObject(Dictionary<string, object> json)
    {
        if (!json.ContainsKey("id"))
            throw new ArgumentException("Object ID is required for modification");

        var objectId = Convert.ToInt32(json["id"]);
        var entity = _entityManager.GetEntity(objectId);

        if (entity == null)
            throw new EntityNotFoundException($"Entity with ID {objectId} not found");

        try
        {
            var settings = _dataParser.ParseEntitySettings(json);
            ApplyEntitySettings(entity, settings);
        }
        catch (Exception e)
        {
            throw new AdapterException($"Error modifying entity: {e.Message}", e);
        }
    }

    public void DeleteObject(Dictionary<string, object> json)
    {
        if (!json.ContainsKey("id"))
            throw new ArgumentException("ID is required for deletion");

        var objectId = Convert.ToInt32(json["id"]);
        var removed = _entityManager.RemoveEntity(objectId);

        if (!removed)
            throw new EntityNotFoundException($"Entity {objectId} not found for deletion");
    }

    private void ApplyEntitySettings(Entity entity, EntitySettings settings)
    {
        if (settings.Position.HasValue)
            entity.SetPosition(settings.Position.Value);

        if (settings.Rotation.HasValue)
            entity.SetRotation(settings.Rotation.Value);

        if (settings.Scale.HasValue)
            entity.SetScale(settings.Scale.Value);

        if (settings.Color.HasValue)
            entity.SetColor(settings.Color.Value);

        if (!string.IsNullOrEmpty(settings.Name))
            entity.entityName = settings.Name;

        if (!string.IsNullOrEmpty(settings.Type))
            entity.entityType = settings.Type;
    }
}