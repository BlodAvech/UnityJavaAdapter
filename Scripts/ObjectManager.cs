using System.Collections.Generic;
using UnityEngine;

public class ObjectManager : MonoBehaviour , IEntityManager
{
    public static ObjectManager Instance { get; private set; }

    [Header("Prefab References")]
    public GameObject cubePrefab;
    public GameObject spherePrefab;
    public GameObject capsulePrefab;
    public GameObject cylinderPrefab;

    private Dictionary<int, Entity> entities = new Dictionary<int, Entity>();
    private static int nextId = 1;

    private void Awake()
    {
        if (Instance == null)
        {
            Instance = this;
            DontDestroyOnLoad(gameObject);
        }
        else
        {
            Destroy(gameObject);
        }
    }

    public GameObject GetPrefabByType(string type)
    {
        switch (type.ToLower())
        {
            case "cube": return cubePrefab;
            case "sphere": return spherePrefab;
            case "capsule": return capsulePrefab;
            case "cylinder": return cylinderPrefab;
            default:
                Debug.LogWarning($"Unknown entity type: {type}, using cube as default");
                return cubePrefab;
        }
    }

    public Entity CreateEntity(string type, string name ,Vector3 position)
    {
        GameObject prefab = GetPrefabByType(type);
        if (prefab == null)
        {
            Debug.LogError($"Prefab for type {type} not found!");
            return null;
        }

        GameObject obj = Instantiate(prefab, position, Quaternion.identity);
        Entity entity = obj.GetComponent<Entity>();

        if (entity == null)
        {
            Debug.LogError("GameEntity component not found on prefab!");
            Destroy(obj);
            return null;
        }

        int entityId = nextId++;
        entity.Initialize(entityId, type , name);

        entities[entityId] = entity;

        
        return entity;
    }

    public Entity GetEntity(int id)
    {
        entities.TryGetValue(id, out Entity entity);
        return entity;
    }

    public bool RemoveEntity(int id)
    {
        if (entities.ContainsKey(id))
        {
            Entity entity = entities[id];
            entities.Remove(id);
            Destroy(entity.gameObject);
            return true;
        }
        return false;
    }

    public void ClearAllEntities()
    {
        foreach (var entity in entities.Values)
        {
            if (entity != null)
                Destroy(entity.gameObject);
        }
        entities.Clear();
        nextId = 1;
    }

    public Dictionary<int, Entity> GetAllEntities()
    {
        return new Dictionary<int, Entity>(entities);
    }

    public int GetEntityCount()
    {
        return entities.Count;
    }
}