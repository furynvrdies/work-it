// Separate inference process. Only fixed model IDs can be downloaded.
const port = process.parentPort
const models = new Map()
async function infer({kind, samples, language, text, cache}, report) {
  const voice = kind === 'speech'
  if (!models.has(kind)) {
    const {pipeline, env} = await import('@huggingface/transformers')
    env.cacheDir = cache
    env.allowLocalModels = false
    const id = voice ? 'onnx-community/whisper-small' : 'onnx-community/Qwen2.5-0.5B-Instruct'
    let last = 0
    const model = await pipeline(voice ? 'automatic-speech-recognition' : 'text-generation', id, {
      device: 'cpu', dtype: voice ? 'q8' : 'q4',
      session_options: {intraOpNumThreads: 4},
      progress_callback: e => {
        if (e.status === 'progress' && Date.now()-last > 200) {
          last = Date.now()
          report('Loading ' + (voice ? 'speech' : 'planner') + ' model' +
            (Number.isFinite(e.progress) ? ' · '+Math.round(e.progress)+'% of file' : '…'))
        }
      }
    })
    models.set(kind, model)
  }
  const run = models.get(kind)
  if (voice) {
    report('Transcribing on this device…')
    const result = await run(new Float32Array(samples), {
      chunk_length_s: 28, stride_length_s: 4, task:'transcribe',
      ...(language === 'auto' ? {} : {language}), num_beams: 3
    })
    return result.text.trim()
  }
  report('Reading your routine…')
  const output = await run([
    {role:'system',content:'You are a sentence splitter. Copy the user transcript verbatim, inserting | between separate activities. Never add, remove, translate, summarise or change words. Preserve every time, number and duration. Output only the text with separators.'},
    {role:'user',content:'Tomorrow at 7 swim then at 8 study'},
    {role:'assistant',content:'Tomorrow at 7 swim | then at 8 study'},
    {role:'user',content:'कल सुबह योग फिर ऑफिस जाना है'},
    {role:'assistant',content:'कल सुबह योग | फिर ऑफिस जाना है'},
    {role:'user',content:text}
  ], {max_new_tokens:Math.min(1536, 80 + text.length*2), do_sample:false, return_full_text:false})
  const value = output[0].generated_text
  return (typeof value === 'string' ? value : value.at(-1).content).trim()
}
if (port) {
  port.on('message', async ({data}) => {
    try {
      const result = await infer(data, progress => port.postMessage({progress}))
      port.postMessage({result})
    } catch (err) {
      console.error('Fury model failed:', err.message)
      port.postMessage({error:'Model unavailable. Check your connection and free space for the first download.'})
    }
  })
}
module.exports = {infer}
