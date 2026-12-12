#!lua name=counter_operations

local function apply_counter_operation(keys, args)
  local operationRecordKey = keys[1]
  local counterUpdatesJson = args[1]
  local operationRecordTimeToLiveSeconds = args[2]

  local existingOperationRecord = redis.call('GET', operationRecordKey)
  if existingOperationRecord then
    return existingOperationRecord
  end

  local counterUpdates = cjson.decode(counterUpdatesJson)
  local valueDifferences = {}
  for _, counterUpdate in ipairs(counterUpdates) do
    local counterKey = counterUpdate.counterKey
    local operationName = counterUpdate.operationName
    local requestedValue = tonumber(counterUpdate.value)
    local currentRawValue = redis.call('GET', counterKey)
    local currentValue = 0
    if currentRawValue ~= false then
      currentValue = tonumber(currentRawValue)
    end

    local valueDifference = requestedValue
    if operationName == 'set' then
      valueDifference = requestedValue - currentValue
    end

    local updatedValue = redis.call('INCRBY', counterKey, valueDifference)
    if tonumber(updatedValue) == 0 then
      redis.call('DEL', counterKey)
    end
    table.insert(valueDifferences, { counterKey = counterKey, valueDifference = valueDifference })
  end

  local operationRecord = cjson.encode({ status = 'APPLIED', valueDifferences = valueDifferences })
  redis.call('SET', operationRecordKey, operationRecord, 'EX', tonumber(operationRecordTimeToLiveSeconds))
  return operationRecord
end

local function compensate_counter_operation(keys, args)
  local operationRecordKey = keys[1]
  local operationRecordTimeToLiveSeconds = args[1]

  local existingOperationRecord = redis.call('GET', operationRecordKey)
  if not existingOperationRecord then
    local compensatedOperationRecord = cjson.encode({ status = 'COMPENSATED', valueDifferences = {} })
    redis.call('SET', operationRecordKey, compensatedOperationRecord, 'EX', tonumber(operationRecordTimeToLiveSeconds))
    return compensatedOperationRecord
  end

  local operationRecord = cjson.decode(existingOperationRecord)
  if operationRecord.status == 'COMPENSATED' then
    return existingOperationRecord
  end

  for differenceIndex = #operationRecord.valueDifferences, 1, -1 do
    local storedValueDifference = operationRecord.valueDifferences[differenceIndex]
    local updatedValue = redis.call(
      'INCRBY',
      storedValueDifference.counterKey,
      -tonumber(storedValueDifference.valueDifference)
    )
    if tonumber(updatedValue) == 0 then
      redis.call('DEL', storedValueDifference.counterKey)
    end
  end

  operationRecord.status = 'COMPENSATED'
  local compensatedOperationRecord = cjson.encode(operationRecord)
  redis.call('SET', operationRecordKey, compensatedOperationRecord, 'EX', tonumber(operationRecordTimeToLiveSeconds))
  return compensatedOperationRecord
end

redis.register_function('apply_counter_operation', apply_counter_operation)
redis.register_function('compensate_counter_operation', compensate_counter_operation)
